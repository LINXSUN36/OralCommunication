package com.linxsun.oral.realtime.audio;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

/**
 * 将客户端上传的原始音频分片（通常是 webm/opus bytes）落盘，便于本地调试。
 *
 * 注意：这不是最终的“可播放音频”，是否可直接播放取决于客户端发送的容器/编码格式。
 */
@Service
public class AudioDumpService {

    private final Path dumpDir;
    private final Path pcmDir;
    private final long maxBytes;

    public AudioDumpService(
            @Value("${realtime.audioDumpDir:./tmp/audio-dumps}") String dumpDir,
            @Value("${realtime.pcmDumpDir:./tmp/audio-pcm}") String pcmDir,
            @Value("${realtime.audioDumpMaxBytes:10485760}") long maxBytes
    ) {
        this.dumpDir = Paths.get(dumpDir);
        this.pcmDir = Paths.get(pcmDir);
        this.maxBytes = maxBytes;
    }

    public long getMaxBytes() {
        return maxBytes;
    }

    public Path saveWebm(String streamId, byte[] bytes) throws IOException {
        Files.createDirectories(dumpDir);
        Path out = dumpDir.resolve("audio-" + streamId + ".webm");
        Files.write(out, bytes);
        return out.toAbsolutePath();
    }

    /**
     * 打开 PCM 输出流（s16le 原始 bytes）。用于“边收边写”的低延迟链路（客户端直接推 PCM）。
     */
    public PcmStream openPcmStream(String streamId) throws IOException {
        Files.createDirectories(pcmDir);
        Path out = pcmDir.resolve("audio-" + streamId + ".pcm").toAbsolutePath();
        OutputStream os = Files.newOutputStream(out, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
        return new PcmStream(out, new BufferedOutputStream(os));
    }

    public record PcmStream(Path path, OutputStream outputStream) {
    }
}

