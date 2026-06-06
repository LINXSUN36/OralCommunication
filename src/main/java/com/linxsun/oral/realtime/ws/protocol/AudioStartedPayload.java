package com.linxsun.oral.realtime.ws.protocol;

/**
 * 服务端确认音频通道已开始：type=server.audio.started
 */
public class AudioStartedPayload {
    private String streamId;

    public AudioStartedPayload() {
    }

    public AudioStartedPayload(String streamId) {
        this.streamId = streamId;
    }

    public String getStreamId() {
        return streamId;
    }

    public void setStreamId(String streamId) {
        this.streamId = streamId;
    }
}

