// websocket.js
class ProjectWebSocket {
    constructor(workerId, onMessageCallback) {
        this.workerId = workerId;
        this.onMessageCallback = onMessageCallback; // 接收回调函数
        this.socket = null;
        this.reconnectInterval = 3000;
        this.connect();
    }

    connect() {
        if (!this.workerId) return;
        const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
        const wsUrl = `${protocol}//localhost:8080/ws/project?workerId=${this.workerId}`;
        this.socket = new WebSocket(wsUrl);

        this.socket.onopen = () => {
            console.log("WebSocket连接成功");
        };

        this.socket.onmessage = (event) => {
            console.log("收到WebSocket消息：", event.data);
            try {
                const message = JSON.parse(event.data);
                // 强制打印回调是否存在
                console.log("回调函数是否存在：", typeof this.onMessageCallback);
                if (this.onMessageCallback) {
                    this.onMessageCallback(message);
                }
                if (message === 'refreshTodo') {
                    window.dispatchEvent(new CustomEvent("refreshTodo"));
                }
            } catch (err) {
                // 如果不是 JSON，尝试作为普通字符串传递
                if (this.onMessageCallback) {
                    this.onMessageCallback(event.data);
                }
                if (event.data === 'refreshTodo') {
                    window.dispatchEvent(new CustomEvent("refreshTodo"));
                }
            }
        };

        this.socket.onclose = () => {
            console.log("WebSocket连接关闭，准备重连...");
            setTimeout(() => this.connect(), this.reconnectInterval);
        };

        this.socket.onerror = (error) => {
            console.error("WebSocket连接错误：", error);
        };
    }

    close() {
        if (this.socket) {
            this.socket.close();
        }
    }
}

export default ProjectWebSocket;