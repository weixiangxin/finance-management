package com.finance.common;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// ProjectWebSocketHandler.java
@Component
public class ProjectWebSocketHandler extends TextWebSocketHandler {
    // 静态连接池：key=workerId，value=WebSocketSession
    private static final Map<String, WebSocketSession> SESSIONS = new ConcurrentHashMap<>();

    // 建立连接时：记录workerId和session
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        // 解析URL中的workerId（关键：确保和前端传的一致）
        Map<String, String> params = parseQueryParams(session.getUri());
        String workerId = params.get("workerId");
        if (workerId != null && !workerId.isEmpty()) {
            SESSIONS.put(workerId, session);
            System.out.println("【WebSocket】连接建立：workerId=" + workerId + "，当前连接数=" + SESSIONS.size());
            System.out.println("【WebSocket】当前所有连接的workerId：" + SESSIONS.keySet());
        } else {
            System.out.println("【WebSocket】连接建立失败：workerId为空");
        }
    }

    // 推送消息给指定worker（补充日志）
    public void sendMessageToWorker(String workerId, String message) {
        System.out.println("【WebSocket】准备推送：workerId=" + workerId + "，消息=" + message);
        System.out.println("【WebSocket】当前连接池中的workerId：" + SESSIONS.keySet());

        WebSocketSession session = SESSIONS.get(workerId);
        if (session == null) {
            System.out.println("【WebSocket】推送失败：无workerId=" + workerId + "的活跃连接");
            return;
        }
        if (!session.isOpen()) {
            System.out.println("【WebSocket】推送失败：workerId=" + workerId + "的连接已关闭");
            SESSIONS.remove(workerId); // 清理无效连接
            return;
        }
        try {
            synchronized (session) {
                if (session.isOpen()) {
                    session.sendMessage(new TextMessage(message));
                    System.out.println("【WebSocket】推送成功：workerId=" + workerId);
                }
            }
        } catch (IOException e) {
            System.err.println("【WebSocket】推送异常：" + e.getMessage());
            SESSIONS.remove(workerId); // 清理异常连接
        }
    }

    /**
     * 推送消息给所有财务人员
     * 财务人员在前端连接时，通常会通过 URL 参数标记身份，或者根据 workerId 的规则识别
     * 这里简单实现为广播给所有当前在线的连接，前端根据业务逻辑判断是否刷新
     */
    public void sendToAllWorkers(String message) {
        System.out.println("【WebSocket】准备广播消息给所有在线人员：" + message);
        SESSIONS.forEach((workerId, session) -> {
            try {
                synchronized (session) {
                    if (session.isOpen()) {
                        session.sendMessage(new TextMessage(message));
                        System.out.println("【WebSocket】广播成功 -> workerId=" + workerId);
                    }
                }
            } catch (IOException e) {
                System.err.println("【WebSocket】广播异常 -> workerId=" + workerId + ": " + e.getMessage());
            }
        });
    }

    // 辅助方法：解析URL参数（比如?workerId=worker004）
    private Map<String, String> parseQueryParams(URI uri) {
        Map<String, String> params = new HashMap<>();
        if (uri == null || uri.getQuery() == null) return params;
        String[] queryParts = uri.getQuery().split("&");
        for (String part : queryParts) {
            String[] keyValue = part.split("=");
            if (keyValue.length == 2) {
                params.put(keyValue[0], keyValue[1]);
            }
        }
        return params;
    }

    // 连接关闭时：移除连接
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        SESSIONS.entrySet().removeIf(entry -> entry.getValue().equals(session));
        System.out.println("【WebSocket】连接关闭，当前连接数=" + SESSIONS.size());
    }
}