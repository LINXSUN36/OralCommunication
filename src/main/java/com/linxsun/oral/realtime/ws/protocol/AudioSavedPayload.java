package com.linxsun.oral.realtime.ws.protocol;

/**
 * 服务端已将音频落盘：type=server.audio.saved
 */
public class AudioSavedPayload {
    private String streamId;
    private String filePath;
    private long bytes;

    public AudioSavedPayload() {
    }

    public AudioSavedPayload(String streamId, String filePath, long bytes) {
        this.streamId = streamId;
        this.filePath = filePath;
        this.bytes = bytes;
    }

    public String getStreamId() {
        return streamId;
    }

    public void setStreamId(String streamId) {
        this.streamId = streamId;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public long getBytes() {
        return bytes;
    }

    public void setBytes(long bytes) {
        this.bytes = bytes;
    }
}

