package com.linxsun.oral.realtime.ws.protocol;

/**
 * 服务端已将音频解码并保存为 PCM：type=server.audio.pcm.saved
 */
public class AudioPcmSavedPayload {
    private String streamId;
    private String filePath;
    private int sampleRate;
    private int channels;

    public AudioPcmSavedPayload() {
    }

    public AudioPcmSavedPayload(String streamId, String filePath, int sampleRate, int channels) {
        this.streamId = streamId;
        this.filePath = filePath;
        this.sampleRate = sampleRate;
        this.channels = channels;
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

    public int getSampleRate() {
        return sampleRate;
    }

    public void setSampleRate(int sampleRate) {
        this.sampleRate = sampleRate;
    }

    public int getChannels() {
        return channels;
    }

    public void setChannels(int channels) {
        this.channels = channels;
    }
}

