package com.linxsun.oral.realtime.ws;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.linxsun.oral.realtime.ws.protocol.ServerAckPayload;
import com.linxsun.oral.realtime.ws.protocol.SessionCreatePayload;
import com.linxsun.oral.realtime.ws.protocol.WsEvent;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.UUID;

/**
 * /realtime WebSocket：最小事件协议
 * - 客户端发送：{"type":"session.create","requestId":"xxx","payload":{"sceneId":"interview","difficulty":"A2"}}
 * - 服务端返回：{"type":"server.ack","requestId":"xxx","payload":{"sessionId":"..."}}
 */
@Component
public class RealtimeWebSocketHandler extends TextWebSocketHandler {

    private final ObjectMapper objectMapper;

    public RealtimeWebSocketHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        // 预留：可以在这里发送 server.ready / 版本信息等（本 PR 不做）
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws IOException {
        WsEvent event = safeReadEvent(message.getPayload());
        if (event == null || event.getType() == null) {
            session.sendMessage(new TextMessage(writeJson(new WsEvent(
                    "server.error",
                    null,
                    "invalid_message"
            ))));
            return;
        }

        switch (event.getType()) {
            case "session.create" -> handleSessionCreate(session, event);
            default -> session.sendMessage(new TextMessage(writeJson(new WsEvent(
                    "server.error",
                    event.getRequestId(),
                    "unsupported_type"
            ))));
        }
    }

    private void handleSessionCreate(WebSocketSession session, WsEvent event) throws IOException {
        SessionCreatePayload payload = convertPayload(event.getPayload(), SessionCreatePayload.class);
        if (payload == null || payload.getSceneId() == null || payload.getSceneId().isBlank()) {
            session.sendMessage(new TextMessage(writeJson(new WsEvent(
                    "server.error",
                    event.getRequestId(),
                    "sceneId_required"
            ))));
            return;
        }

        // 最小实现：生成 sessionId 返回。后续 PR 再接入“场景/状态机/ASR/TTS”等。
        String sessionId = UUID.randomUUID().toString();
        WsEvent ack = new WsEvent("server.ack", event.getRequestId(), new ServerAckPayload(sessionId));
        session.sendMessage(new TextMessage(writeJson(ack)));
    }

    private WsEvent safeReadEvent(String json) {
        try {
            return objectMapper.readValue(json, WsEvent.class);
        } catch (Exception e) {
            return null;
        }
    }

    private String writeJson(Object obj) throws JsonProcessingException {
        return objectMapper.writeValueAsString(obj);
    }

    private <T> T convertPayload(Object payload, Class<T> clazz) {
        if (payload == null) {
            return null;
        }
        // payload 可能是 LinkedHashMap，也可能是 JsonNode；这里统一转 JsonNode 再反序列化
        JsonNode node = objectMapper.valueToTree(payload);
        try {
            return objectMapper.treeToValue(node, clazz);
        } catch (JsonProcessingException e) {
            return null;
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        // 预留：清理会话资源（本 PR 不做）
    }
}

