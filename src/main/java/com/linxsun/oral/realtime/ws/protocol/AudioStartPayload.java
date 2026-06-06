package com.linxsun.oral.realtime.ws.protocol;

/**
 * 客户端开始发送音频：type=audio.start
 */
public class AudioStartPayload {
    private String codec;       // e.g. opus
    private String container;   // e.g. webm
    private Integer sampleRate; // e.g. 48000
    private Integer channels;   // e.g. 1
    private Integer chunkMs;    // e.g. 200

    public String getCodec() {
        return codec;
    }

    public void setCodec(String codec) {
        this.codec = codec;
    }

    public String getContainer() {
        return container;
    }

    public void setContainer(String container) {
        this.container = container;
    }

    public Integer getSampleRate() {
        return sampleRate;
    }

    public void setSampleRate(Integer sampleRate) {
        this.sampleRate = sampleRate;
    }

    public Integer getChannels() {
        return channels;
    }

    public void setChannels(Integer channels) {
        this.channels = channels;
    }

    public Integer getChunkMs() {
        return chunkMs;
    }

    public void setChunkMs(Integer chunkMs) {
        this.chunkMs = chunkMs;
    }
}

