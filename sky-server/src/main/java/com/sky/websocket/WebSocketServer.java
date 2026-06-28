package com.sky.websocket;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.websocket.OnClose;
import javax.websocket.OnError;
import javax.websocket.OnMessage;
import javax.websocket.OnOpen;
import javax.websocket.Session;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@ServerEndpoint("/ws/{token}")
@Component
@Slf4j
public class WebSocketServer {

    private static final Map<String, Session> SESSIONS = new ConcurrentHashMap<>();
    private static final Map<String, String> SESSION_TOKEN_MAP = new ConcurrentHashMap<>();
    
    private static ObjectMapper objectMapper;

    @OnOpen
    public void onOpen(Session session, @PathParam("token") String token) {
        String sessionId = session.getId();
        SESSIONS.put(sessionId, session);
        SESSION_TOKEN_MAP.put(sessionId, token);
        log.info("WebSocket连接建立，sessionId: {}, token: {}", sessionId, token);
        log.info("当前在线客户端数: {}", SESSIONS.size());
    }

    @OnClose
    public void onClose(Session session) {
        String sessionId = session.getId();
        String token = SESSION_TOKEN_MAP.get(sessionId);
        SESSIONS.remove(sessionId);
        SESSION_TOKEN_MAP.remove(sessionId);
        log.info("WebSocket连接关闭，sessionId: {}, token: {}", sessionId, token);
        log.info("当前在线客户端数: {}", SESSIONS.size());
    }

    @OnMessage
    public void onMessage(String message, Session session) {
        log.info("收到WebSocket消息，sessionId: {}, message: {}", session.getId(), message);
    }

    @OnError
    public void onError(Session session, Throwable error) {
        log.error("WebSocket错误，sessionId: {}, error: {}", session.getId(), error.getMessage());
    }

    public static void sendMessageToAll(String message) {
        for (Session session : SESSIONS.values()) {
            if (session.isOpen()) {
                try {
                    session.getBasicRemote().sendText(message);
                } catch (IOException e) {
                    log.error("发送消息失败，sessionId: {}", session.getId(), e);
                }
            }
        }
    }

    public static void sendMessageToAll(Object obj) {
        try {
            String message = objectMapper.writeValueAsString(obj);
            sendMessageToAll(message);
        } catch (Exception e) {
            log.error("发送消息失败", e);
        }
    }

    public static int getOnlineCount() {
        return SESSIONS.size();
    }

    @org.springframework.beans.factory.annotation.Autowired
    public void setObjectMapper(ObjectMapper objectMapper) {
        WebSocketServer.objectMapper = objectMapper;
    }
}