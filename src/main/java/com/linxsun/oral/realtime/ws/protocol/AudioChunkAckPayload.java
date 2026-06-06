package com.linxsun.oral.realtime.ws.protocol;

/**
 * 服务端确认收到音频分片：type=server.audio.ack
 */
public class AudioChunkAckPayload {
    private int seq;
    private int receivedBytes;

    public AudioChunkAckPayload() {
    }

    public AudioChunkAckPayload(int seq, int receivedBytes) {
        this.seq = seq;
        this.receivedBytes = receivedBytes;
    }

    public int getSeq() {
        return seq;
    }

    public void setSeq(int seq) {
        this.seq = seq;
    }

    public int getReceivedBytes() {
        return receivedBytes;
    }

    public void setReceivedBytes(int receivedBytes) {
        this.receivedBytes = receivedBytes;
    }
}

