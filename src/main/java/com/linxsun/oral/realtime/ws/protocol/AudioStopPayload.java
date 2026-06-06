package com.linxsun.oral.realtime.ws.protocol;

/**
 * 客户端停止发送音频：type=audio.stop
 */
public class AudioStopPayload {
    private String reason;

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}

