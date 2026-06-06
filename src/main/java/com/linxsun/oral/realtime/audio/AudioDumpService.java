package com.linxsun.oral.realtime.audio;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 将客户端上传的原始音频分片（通常是 webm/opus bytes）落盘，便于本地调试。
 *
 * 注意：这不是最终的“可播放音频”，是否可直接播放取决于客户端发送的容器/编码格式。
 */
@Service
public class AudioDumpService {

    private final Path dumpDir;
    private final long maxBytes;

    public AudioDumpService(
            @Value("${realtime.audioDumpDir:./tmp/audio-dumps}") String dumpDir,
            @Value("${realtime.audioDumpMaxBytes:10485760}") long maxBytes
    ) {
        this.dumpDir = Paths.get(dumpDir);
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
}

