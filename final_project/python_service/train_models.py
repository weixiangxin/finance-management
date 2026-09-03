import torch
import torch.nn as nn
import torch.nn.functional as F
import numpy as np
import os
import mysql.connector
from mysql.connector import Error

# Ensure the script runs in the directory where it's located
os.chdir(os.path.dirname(os.path.abspath(__file__)))

# Database configuration
DB_CONFIG = {
    'host': 'localhost',
    'database': 'financial_leasing',
    'user': 'root',
    'password': '123456'
}

def get_db_connection():
    try:
        connection = mysql.connector.connect(**DB_CONFIG)
        return connection
    except Error as e:
        print(f"Error connecting to MySQL: {e}")
        return None

# ----------------- Data Processing -----------------
def fetch_lstm_data():
    conn = get_db_connection()
    if not conn: return None
    
    cursor = conn.cursor(dictionary=True)
    # 按项目创建时间排序，以便形成时序数据
    query = """
        SELECT p.price, p.term, e.cost, e.type, e.condition, c.interest 
        FROM project p
        JOIN equipment e ON p.equipment_id = e.equipment_id
        JOIN contract c ON p.project_id = c.project_id
        WHERE c.status != '待放款'
        ORDER BY p.project_id ASC
    """
    cursor.execute(query)
    rows = cursor.fetchall()
    conn.close()
    
    if not rows: return None
    
    # 更新为指定的四种设备类别
    type_map = {'Internet': 0, 'Transport': 1, 'Engineering': 2, 'Energy': 3}
    # 按类型分组存储特征和目标，以便在同一类型内构建序列
    data_by_type = {0: [], 1: [], 2: [], 3: []}
    
    for row in rows:
        cost = float(row['cost'] or 0)
        e_type_str = str(row['type'])
        e_type = type_map.get(e_type_str, -1)
        if e_type == -1: continue # 过滤掉不在指定类型内的
        
        term = float(row['term'] or 1)
        condition_val = 1.0 if '新' in str(row['condition']) else 0.7
        residual = cost * condition_val
        
        data_by_type[e_type].append({
            'features': [cost, e_type, term, residual],
            'target': [float(row['interest'] or 0)]
        })
        
    return data_by_type

def fetch_gnn_data():
    conn = get_db_connection()
    if not conn: return None, None, None
    
    cursor = conn.cursor(dictionary=True)
    cursor.execute("SELECT user_id, type, money, defaults_score, score FROM user")
    users = cursor.fetchall()
    conn.close()
    
    if not users: return None, None, None
    
    features = []
    labels = []
    user_types = []
    
    for user in users:
        u_type = str(user.get('type', '个人'))
        if u_type in ['A', '央企国企']: level_score = 100.0
        elif u_type in ['B', '科技公司', '金融公司']: level_score = 80.0
        else: level_score = 60.0
            
        money = float(user.get('money', 0) or 0)
        money_score = min(100.0, np.log10(money / 1000.0 + 1.0) * 15.0)
        defaults_score = float(user.get('defaults_score', 100) or 100)
        
        features.append([level_score, money_score, defaults_score])
        labels.append([float(user.get('score', 80) or 80)])
        user_types.append(u_type)
        
    # Build adjacency matrix based on user type
    n = len(users)
    adj = np.eye(n)
    for i in range(n):
        for j in range(i + 1, n):
            if user_types[i] == user_types[j]:
                adj[i][j] = adj[j][i] = 1
                
    # Normalize adjacency
    rowsum = np.array(adj.sum(1))
    d_inv_sqrt = np.power(rowsum, -0.5).flatten()
    d_inv_sqrt[np.isinf(d_inv_sqrt)] = 0.
    adj_norm = np.diag(d_inv_sqrt).dot(adj).dot(np.diag(d_inv_sqrt))
    
    return torch.FloatTensor(features), torch.FloatTensor(adj_norm), torch.FloatTensor(labels)

# ----------------- Models -----------------
class LSTMModel(nn.Module):
    def __init__(self, input_size, hidden_size, num_layers, output_size):
        super(LSTMModel, self).__init__()
        self.hidden_size = hidden_size
        self.num_layers = num_layers
        self.lstm = nn.LSTM(input_size, hidden_size, num_layers, batch_first=True)
        self.fc = nn.Linear(hidden_size, output_size)

    def forward(self, x):
        h0 = torch.zeros(self.num_layers, x.size(0), self.hidden_size).to(x.device)
        c0 = torch.zeros(self.num_layers, x.size(0), self.hidden_size).to(x.device)
        out, _ = self.lstm(x, (h0, c0))
        out = self.fc(out[:, -1, :])
        return out

def train_lstm():
    print("Training LSTM model...")
    input_size = 4
    hidden_size = 32
    num_layers = 2
    output_size = 1
    seq_len = 5 # 更新序列长度为 5
    
    model = LSTMModel(input_size, hidden_size, num_layers, output_size)
    criterion = nn.MSELoss()
    optimizer = torch.optim.Adam(model.parameters(), lr=0.01)
    
    # 获取按类型分组的数据
    data_by_type = fetch_lstm_data()
    
    x_list = []
    y_list = []
    
    if data_by_type:
        for t in data_by_type:
            type_data = data_by_type[t]
            if len(type_data) >= seq_len:
                # 在相同类型内构建序列
                for i in range(len(type_data) - (seq_len - 1)):
                    seq_features = [d['features'] for d in type_data[i:i+seq_len]]
                    target = type_data[i+(seq_len-1)]['target']
                    x_list.append(torch.FloatTensor(seq_features).unsqueeze(0))
                    y_list.append(torch.FloatTensor(target).unsqueeze(0))
    
    if x_list:
        print(f"Using {len(x_list)} real sequences for LSTM (sequence length {seq_len})")
        x = torch.cat(x_list, dim=0) # [batch, 5, 4]
        y = torch.cat(y_list, dim=0) # [batch, 1]
    else:
        print(f"Using synthetic data for LSTM (sequence length {seq_len})")
        batch_size = 16
        x = torch.randn(batch_size, seq_len, input_size)
        y = torch.randn(batch_size, output_size) * 0.01
    
    for epoch in range(100):
        outputs = model(x)
        loss = criterion(outputs, y)
        optimizer.zero_grad()
        loss.backward()
        optimizer.step()
    
    torch.save(model.state_dict(), 'lstm_model.pth')
    print("LSTM model saved as lstm_model.pth")

# ----------------- GNN Model -----------------
class GCNLayer(nn.Module):
    def __init__(self, in_features, out_features):
        super(GCNLayer, self).__init__()
        self.weight = nn.Parameter(torch.FloatTensor(in_features, out_features))
        nn.init.xavier_uniform_(self.weight)

    def forward(self, x, adj):
        support = torch.mm(x, self.weight)
        output = torch.mm(adj, support)
        return output

class GNNModel(nn.Module):
    def __init__(self, in_features, hidden_features, out_features):
        super(GNNModel, self).__init__()
        self.gcn1 = GCNLayer(in_features, hidden_features)
        self.gcn2 = GCNLayer(hidden_features, out_features)

    def forward(self, x, adj):
        x = F.relu(self.gcn1(x, adj))
        x = self.gcn2(x, adj)
        return x

def train_gnn():
    print("Training GNN model...")
    in_features = 3
    hidden_features = 16
    out_features = 1
    
    model = GNNModel(in_features, hidden_features, out_features)
    criterion = nn.MSELoss()
    optimizer = torch.optim.Adam(model.parameters(), lr=0.01)
    
    # Try fetching real data
    x_real, adj_real, y_real = fetch_gnn_data()
    
    if x_real is not None and len(x_real) > 0:
        print(f"Using {len(x_real)} real users for GNN")
        x = x_real
        adj = adj_real
        y = y_real
    else:
        print("Using synthetic data for GNN")
        num_users = 10
        x = torch.randn(num_users, in_features)
        adj = torch.eye(num_users)
        y = torch.randn(num_users, out_features)
    
    for epoch in range(100):
        outputs = model(x, adj)
        loss = criterion(outputs, y)
        optimizer.zero_grad()
        loss.backward()
        optimizer.step()
        
    torch.save(model.state_dict(), 'gnn_model.pth')
    print("GNN model saved as gnn_model.pth")

if __name__ == '__main__':
    train_lstm()
    train_gnn()
