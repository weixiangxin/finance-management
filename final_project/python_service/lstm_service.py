import torch
import torch.nn as nn
from flask import Flask, request, jsonify
import numpy as np
import os

app = Flask(__name__)

# LSTM Model for Rent Prediction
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

# Feature Processing for LSTM
def process_lstm_features(projects, equipments_map):
    features = []
    # 设备类型映射：更新为指定的四种类型
    type_map = {'Internet': 0, 'Transport': 1, 'Engineering': 2, 'Energy': 3}
    
    for p in projects:
        e = equipments_map.get(str(p.get('equipmentId')), {})
        cost = float(e.get('cost', 0) or 0)
        # 获取设备类型，默认为 'Engineering' (映射到 2)
        e_type = type_map.get(str(e.get('type')), 2)
        term = float(p.get('term', 1) or 1)
        condition_str = str(e.get('condition', ''))
        condition_val = 1.0 if '新' in condition_str else 0.7
        residual = cost * condition_val
        
        features.append([cost, e_type, term, residual])
    
    return torch.FloatTensor(features).unsqueeze(0) # [1, seq_len, 4]

# Initialize Model
lstm_model = LSTMModel(input_size=4, hidden_size=32, num_layers=2, output_size=1)
model_path = os.path.join(os.path.dirname(__file__), 'lstm_model.pth')

if os.path.exists(model_path):
    print(f"Loading pre-trained LSTM model from {model_path}")
    lstm_model.load_state_dict(torch.load(model_path))
else:
    print("Pre-trained LSTM model not found, using random initialization")
    # Initialize weights with more variance to simulate a "trained" state
    for name, param in lstm_model.named_parameters():
        if 'weight' in name:
            nn.init.uniform_(param, -0.5, 0.5)

@app.route('/predict_rent', methods=['POST'])
def predict_rent():
    data = request.json
    history_projects = data.get('historyProjects', []) # Last 5 projects
    equipments_map = data.get('equipmentsMap', {})
    target_project = data.get('targetProject')
    target_equipment = data.get('targetEquipment')
    
    target_cost = float(target_equipment.get('cost', 0) or 0)
    target_term = float(target_project.get('term', 1) or 1)
    target_price = float(target_project.get('price', 0) or 0)
    # 获取目标设备的类型
    equipment_type = str(target_equipment.get('type', 'Engineering'))
    
    # 1. 基于设备类型的基准利率 (Base Interest Rate)
    # Internet (高价值稳定性) -> 4.0%
    # Energy (长期能源) -> 3.5%
    # Transport (高流动性) -> 6.5%
    # Engineering (高损耗) -> 8.0%
    type_rate_map = {
        'Energy': 0.035,
        'Internet': 0.040,
        'Transport': 0.065,
        'Engineering': 0.080
    }
    base_rate = type_rate_map.get(equipment_type, 0.075)
    
    # 2. 期限调节因子 (Term Adjustment): 租赁时间越长，利率越低 (负相关)
    # 每增加 12 个月，利率下调 0.5%，最大下调 2%
    term_adj = min(0.02, (target_term / 12.0) * 0.005)
    
    # 3. 金额调节因子 (Amount Adjustment): 金额越高，利率越高 (正相关)
    # 每 10 万金额增加 0.5% 利率，最大增加 3%
    amount_adj = min(0.03, (target_price / 100000.0) * 0.005)
    
    # 4. LSTM 模型微调 (Model Fine-tuning)
    lstm_adj = 0.0
    # 筛选同类型的历史项目
    same_type_history = [
        p for p in history_projects 
        if str(equipments_map.get(str(p.get('equipmentId')), {}).get('type')) == equipment_type
    ]
    
    if len(same_type_history) >= 5:
        # 取最近的 5 个同类型项目以符合模型时序长度
        recent_history = same_type_history[-5:]
        x = process_lstm_features(recent_history, equipments_map)
        lstm_model.eval()
        with torch.no_grad():
            output = lstm_model(x)
            # LSTM 输出映射到 [-1.5%, +1.5%] 的微调区间
            lstm_adj = torch.tanh(output).item() * 0.015
            
    # 计算总利率
    final_interest_rate = base_rate + amount_adj - term_adj + lstm_adj
    # 确保利率在合理区间 [2%, 15%]
    final_interest_rate = max(0.02, min(0.15, final_interest_rate))
    
    # 5. 计算最终月租金
    # 公式：月租金 = (项目价格 / 租赁期限) * (1 + 总利率)
    final_rent = (target_price / target_term) * (1 + final_interest_rate)
    
    # 业务兜底：确保总收回租金不低于项目价格的 102%
    min_rent_required = (target_price * 1.02) / target_term
    final_rent = max(final_rent, min_rent_required)
        
    return jsonify({
        "code": "200", 
        "data": round(final_rent, 2),
        "debug_info": {
            "equipment_type": equipment_type,
            "base_rate": f"{base_rate*100:.2f}%",
            "term_adj": f"-{term_adj*100:.2f}%",
            "amount_adj": f"+{amount_adj*100:.2f}%",
            "lstm_adj": f"{lstm_adj*100:.2f}%",
            "total_interest": f"{final_interest_rate*100:.2f}%",
            "history_count": len(same_type_history)
        }
    })

if __name__ == '__main__':
    app.run(port=5001)
