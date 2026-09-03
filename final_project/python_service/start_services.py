import subprocess
import time
import sys
import os

def start_services():
    # 获取当前脚本所在目录
    base_dir = os.path.dirname(os.path.abspath(__file__))
    
    gnn_path = os.path.join(base_dir, 'gnn_service.py')
    lstm_path = os.path.join(base_dir, 'lstm_service.py')
    
    print("正在启动 GNN 服务 (Port: 5000)...")
    gnn_proc = subprocess.Popen([sys.executable, gnn_path])
    
    print("正在启动 LSTM 服务 (Port: 5001)...")
    lstm_proc = subprocess.Popen([sys.executable, lstm_path])
    
    print("\n服务已在后台运行:")
    print(f"- GNN 服务: http://127.0.0.1:5000")
    print(f"- LSTM 服务: http://127.0.0.1:5001")
    print("\n按 Ctrl+C 停止所有服务...")
    
    try:
        while True:
            time.sleep(1)
            # 检查子进程是否还在运行
            if gnn_proc.poll() is not None:
                print("警告: GNN 服务已停止")
            if lstm_proc.poll() is not None:
                print("警告: LSTM 服务已停止")
    except KeyboardInterrupt:
        print("\n正在停止服务...")
        gnn_proc.terminate()
        lstm_proc.terminate()
        print("服务已停止。")

if __name__ == "__main__":
    start_services()
