package com.linxsun.oral.realtime.ws;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.linxsun.oral.realtime.audio.AudioDecodeService;
import com.linxsun.oral.realtime.audio.AudioDumpService;
import com.linxsun.oral.realtime.ws.protocol.AudioChunkAckPayload;
import com.linxsun.oral.realtime.ws.protocol.AudioPcmSavedPayload;
import com.linxsun.oral.realtime.ws.protocol.AudioSavedPayload;
import com.linxsun.oral.realtime.ws.protocol.AudioStartPayload;
import com.linxsun.oral.realtime.ws.protocol.AudioStartedPayload;
import com.linxsun.oral.realtime.ws.protocol.AudioStopPayload;
import com.linxsun.oral.realtime.ws.protocol.ServerAckPayload;
import com.linxsun.oral.realtime.ws.protocol.SessionCreatePayload;
import com.linxsun.oral.realtime.ws.protocol.WsEvent;
import com.linxsun.oral.scene.SceneService;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.BinaryMessage;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.AbstractWebSocketHandler;

import java.io.IOException;
import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.file.Path;
import java.util.UUID;

/**
 * /realtime WebSocket：最小事件协议
 * - 客户端发送：{"type":"session.create","requestId":"xxx","payload":{"sceneId":"interview","difficulty":"A2"}}
 * - 服务端返回：{"type":"server.ack","requestId":"xxx","payload":{"sessionId":"..."}}
 *
 * 语音分片（本 PR 新增）：
 * 1) 文本帧：audio.start / audio.stop
 * 2) 二进制帧：audio.chunk（前 4 字节为 int32 seq，后续为音频 bytes）
 */
@Component
public class RealtimeWebSocketHandler extends AbstractWebSocketHandler {

    private static final String ATTR_SESSION_ID = "realtime.sessionId";
    private static final String ATTR_SCENE_ID = "realtime.sceneId";
    private static final String ATTR_AUDIO_ACTIVE = "realtime.audioActive";
    private static final String ATTR_AUDIO_STREAM_ID = "realtime.audioStreamId";
    private static final String ATTR_AUDIO_BUFFER = "realtime.audioBuffer";

    private final ObjectMapper objectMapper;
    private final AudioDumpService audioDumpService;
    private final AudioDecodeService audioDecodeService;
    private final SceneService sceneService;

    public RealtimeWebSocketHandler(
            ObjectMapper objectMapper,
            AudioDumpService audioDumpService,
            AudioDecodeService audioDecodeService,
            SceneService sceneService
    ) {
        this.objectMapper = objectMapper;
        this.audioDumpService = audioDumpService;
        this.audioDecodeService = audioDecodeService;
        this.sceneService = sceneService;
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
            case "audio.start" -> handleAudioStart(session, event);
            case "audio.stop" -> handleAudioStop(session, event);
            default -> session.sendMessage(new TextMessage(writeJson(new WsEvent(
                    "server.error",
                    event.getRequestId(),
                    "unsupported_type"
            ))));
        }
    }

    @Override
    protected void handleBinaryMessage(WebSocketSession session, BinaryMessage message) throws IOException {
        if (!isAudioActive(session)) {
            session.sendMessage(new TextMessage(writeJson(new WsEvent(
                    "server.error",
                    null,
                    "audio_not_started"
            ))));
            return;
        }

        ByteBuffer buf = message.getPayload();
        if (buf.remaining() < 4) {
            session.sendMessage(new TextMessage(writeJson(new WsEvent(
                    "server.error",
                    null,
                    "invalid_audio_chunk"
            ))));
            return;
        }

        int seq = buf.getInt(); // 前 4 字节：int32 seq
        int audioBytes = buf.remaining(); // 剩余：音频 bytes（原始数据，通常为 webm/opus）

        ByteArrayOutputStream audioBuffer = getAudioBuffer(session);
        if (audioBuffer == null) {
            session.sendMessage(new TextMessage(writeJson(new WsEvent(
                    "server.error",
                    null,
                    "audio_buffer_missing"
            ))));
            return;
        }

        if ((long) audioBuffer.size() + audioBytes > audioDumpService.getMaxBytes()) {
            session.getAttributes().put(ATTR_AUDIO_ACTIVE, false);
            session.sendMessage(new TextMessage(writeJson(new WsEvent(
                    "server.error",
                    null,
                    "audio_too_large"
            ))));
            return;
        }

        byte[] bytes = new byte[audioBytes];
        buf.get(bytes);
        audioBuffer.write(bytes);

        WsEvent ack = new WsEvent(
                "server.audio.ack",
                null,
                new AudioChunkAckPayload(seq, audioBytes)
        );
        session.sendMessage(new TextMessage(writeJson(ack)));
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

        // 校验 sceneId 是否存在（避免后续“场景/状态机/对话”接入后出现非法会话）。
        if (sceneService.findById(payload.getSceneId()).isEmpty()) {
            session.sendMessage(new TextMessage(writeJson(new WsEvent(
                    "server.error",
                    event.getRequestId(),
                    "scene_not_found"
            ))));
            return;
        }

        // 最小实现：生成 sessionId 返回。后续 PR 再接入“场景/状态机/ASR/TTS”等。
        String sessionId = UUID.randomUUID().toString();
        session.getAttributes().put(ATTR_SESSION_ID, sessionId);
        session.getAttributes().put(ATTR_SCENE_ID, payload.getSceneId());
        WsEvent ack = new WsEvent("server.ack", event.getRequestId(), new ServerAckPayload(sessionId));
        session.sendMessage(new TextMessage(writeJson(ack)));
    }

    private void handleAudioStart(WebSocketSession session, WsEvent event) throws IOException {
        if (getSessionId(session) == null) {
            session.sendMessage(new TextMessage(writeJson(new WsEvent(
                    "server.error",
                    event.getRequestId(),
                    "session_required"
            ))));
            return;
        }

        AudioStartPayload payload = convertPayload(event.getPayload(), AudioStartPayload.class);
        // payload 允许为空（使用默认值），本 PR 只做状态切换与 ACK

        session.getAttributes().put(ATTR_AUDIO_ACTIVE, true);
        String streamId = UUID.randomUUID().toString();
        session.getAttributes().put(ATTR_AUDIO_STREAM_ID, streamId);
        session.getAttributes().put(ATTR_AUDIO_BUFFER, new ByteArrayOutputStream());

        WsEvent started = new WsEvent(
                "server.audio.started",
                event.getRequestId(),
                new AudioStartedPayload(streamId)
        );
        session.sendMessage(new TextMessage(writeJson(started)));
    }

    private void handleAudioStop(WebSocketSession session, WsEvent event) throws IOException {
        if (!isAudioActive(session)) {
            session.sendMessage(new TextMessage(writeJson(new WsEvent(
                    "server.error",
                    event.getRequestId(),
                    "audio_not_started"
            ))));
            return;
        }
        AudioStopPayload payload = convertPayload(event.getPayload(), AudioStopPayload.class);
        // payload 预留：可携带 reason / duration 等（本 PR 不做业务处理）

        session.getAttributes().put(ATTR_AUDIO_ACTIVE, false);

        String streamId = getAudioStreamId(session);
        ByteArrayOutputStream audioBuffer = getAudioBuffer(session);
        if (streamId != null && audioBuffer != null) {
            try {
                Path savedPath = audioDumpService.saveWebm(streamId, audioBuffer.toByteArray());
                session.sendMessage(new TextMessage(writeJson(new WsEvent(
                        "server.audio.saved",
                        event.getRequestId(),
                        new AudioSavedPayload(streamId, savedPath.toString(), audioBuffer.size())
                ))));

                // 解码为 PCM（用于后续 ASR 调试）。如果失败，仅返回错误事件，不影响 audio.stopped。
                try {
                    Path pcmPath = audioDecodeService.decodeWebmToPcm16kMono(streamId, savedPath);
                    session.sendMessage(new TextMessage(writeJson(new WsEvent(
                            "server.audio.pcm.saved",
                            event.getRequestId(),
                            new AudioPcmSavedPayload(streamId, pcmPath.toString(), 16000, 1)
                    ))));
                } catch (Exception e) {
                    session.sendMessage(new TextMessage(writeJson(new WsEvent(
                            "server.error",
                            event.getRequestId(),
                            "audio_decode_failed"
                    ))));
                }
            } catch (Exception e) {
                session.sendMessage(new TextMessage(writeJson(new WsEvent(
                        "server.error",
                        event.getRequestId(),
                        "audio_save_failed"
                ))));
            }
        }

        session.getAttributes().remove(ATTR_AUDIO_STREAM_ID);
        session.getAttributes().remove(ATTR_AUDIO_BUFFER);

        session.sendMessage(new TextMessage(writeJson(new WsEvent(
                "server.audio.stopped",
                event.getRequestId(),
                payload == null ? null : payload
        ))));
    }

    private boolean isAudioActive(WebSocketSession session) {
        Object v = session.getAttributes().get(ATTR_AUDIO_ACTIVE);
        return v instanceof Boolean b && b;
    }

    private String getSessionId(WebSocketSession session) {
        Object v = session.getAttributes().get(ATTR_SESSION_ID);
        return v == null ? null : v.toString();
    }

    private String getAudioStreamId(WebSocketSession session) {
        Object v = session.getAttributes().get(ATTR_AUDIO_STREAM_ID);
        return v == null ? null : v.toString();
    }

    private ByteArrayOutputStream getAudioBuffer(WebSocketSession session) {
        Object v = session.getAttributes().get(ATTR_AUDIO_BUFFER);
        return v instanceof ByteArrayOutputStream b ? b : null;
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

