package com.finance.common;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final ProjectWebSocketHandler projectWebSocketHandler;

    // 注入自定义的WebSocket处理器
    public WebSocketConfig(ProjectWebSocketHandler projectWebSocketHandler) {
        this.projectWebSocketHandler = projectWebSocketHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // 注册WebSocket处理器，指定访问路径，允许跨域
        registry.addHandler(projectWebSocketHandler, "/ws/project")
                .setAllowedOrigins("*"); // 生产环境需指定具体域名
    }
}