package com.linxsun.oral.realtime.ws.protocol;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * WebSocket 事件消息（最小协议）。
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WsEvent {
    private String type;
    private String requestId;
    private Object payload;

    public WsEvent() {
    }

    public WsEvent(String type, String requestId, Object payload) {
        this.type = type;
        this.requestId = requestId;
        this.payload = payload;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public Object getPayload() {
        return payload;
    }

    public void setPayload(Object payload) {
        this.payload = payload;
    }
}

