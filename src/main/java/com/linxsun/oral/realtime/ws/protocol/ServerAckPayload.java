package com.linxsun.oral.realtime.ws.protocol;

/**
 * 服务端确认：type=server.ack
 */
public class ServerAckPayload {
    private String sessionId;

    public ServerAckPayload() {
    }

    public ServerAckPayload(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
}

