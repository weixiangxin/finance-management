import torch
import torch.nn as nn
import torch.nn.functional as F
from flask import Flask, request, jsonify
import numpy as np
import os

app = Flask(__name__)

# Simple GNN Model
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
        # 增加 tanh 限制输出在 (-1, 1) 之间，避免评分过大
        return torch.tanh(x)

# Feature Processing
def process_features(users):
    features = []
    user_id_map = {}
    
    for i, user in enumerate(users):
        u_type = str(user.get('type', 'C'))
        if u_type in ['A', '国企']:
            level_score = 100.0
        elif u_type in ['B', '其他']:
            level_score = 80.0
        else:
            level_score = 60.0
            
        money = float(user.get('money', 0) or 0)
        money_score = min(100.0, np.log10(money / 1000.0 + 1.0) * 15.0)
        
        # 调整：如果不存在则默认为 80，而不是 100，以更保守地评估
        defaults_score = float(user.get('defaultsScore', 80) or 80)
        
        features.append([level_score, money_score, defaults_score])
        user_id_map[user['userId']] = i
        
    return torch.FloatTensor(features), user_id_map

# Adjacency Matrix
def build_adjacency(users):
    n = len(users)
    adj = np.eye(n)
    
    for i in range(n):
        for j in range(i + 1, n):
            if users[i].get('type') == users[j].get('type'):
                adj[i][j] = 1
                adj[j][i] = 1
                
    rowsum = np.array(adj.sum(1))
    d_inv_sqrt = np.power(rowsum, -0.5).flatten()
    d_inv_sqrt[np.isinf(d_inv_sqrt)] = 0.
    d_mat_inv_sqrt = np.diag(d_inv_sqrt)
    adj_normalized = d_mat_inv_sqrt.dot(adj).dot(d_mat_inv_sqrt)
    
    return torch.FloatTensor(adj_normalized)

# Initialize Model
model = GNNModel(in_features=3, hidden_features=16, out_features=1)
model_path = os.path.join(os.path.dirname(__file__), 'gnn_model.pth')

if os.path.exists(model_path):
    print(f"Loading pre-trained GNN model from {model_path}")
    model.load_state_dict(torch.load(model_path))
else:
    print("Pre-trained GNN model not found, using default initialization")

@app.route('/predict', methods=['POST'])
def predict():
    data = request.json
    users = data.get('users', [])
    target_user_id = data.get('targetUserId')
    
    if not users or not target_user_id:
        return jsonify({"code": "400", "msg": "Invalid data"}), 400
    
    x, user_id_map = process_features(users)
    adj = build_adjacency(users)
    
    if target_user_id not in user_id_map:
        return jsonify({"code": "404", "msg": "User not found"}), 404
    
    model.eval()
    with torch.no_grad():
        output = model(x, adj)
        
    raw_score = output[user_id_map[target_user_id]].item()
    base_features = x[user_id_map[target_user_id]]
    
    # 进一步优化权重：增加 GNN 影响权重，降低基准特征的主导地位
    # level_score (0), money_score (1), defaults_score (2)
    # 调整比例：0.3 * level + 0.1 * money + 0.4 * defaults = 0.8 total
    # 剩下的由 GNN 结果决定，使模型更有区分度
    baseline = (0.3 * base_features[0] + 0.1 * base_features[1] + 0.4 * base_features[2]).item()
    
    # GNN 结果调整范围更大，比如 +/- 20分，使评分不总是堆积在 100
    gnn_adjustment = raw_score * 20.0
    final_score = baseline + gnn_adjustment
    
    # 确保评分在合理范围内
    final_score = min(98.0, max(40.0, final_score))
    
    return jsonify({"code": "200", "data": final_score})

if __name__ == '__main__':
    app.run(port=5000)

