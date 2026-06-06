package com.linxsun.oral.realtime.audio;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 使用 FFmpeg 将 webm/opus 解码为 PCM（s16le/16k/mono），便于后续对接 ASR。
 *
 * 约束：
 * - FFmpeg 不存在时，不影响主流程（由调用方决定如何降级/提示）
 */
@Service
public class AudioDecodeService {

    private final String ffmpegPath;
    private final Path pcmDir;
    private final Duration timeout;

    public AudioDecodeService(
            @Value("${realtime.ffmpegPath:ffmpeg}") String ffmpegPath,
            @Value("${realtime.pcmDumpDir:./tmp/audio-pcm}") String pcmDir,
            @Value("${realtime.ffmpegTimeoutSeconds:10}") long timeoutSeconds
    ) {
        this.ffmpegPath = ffmpegPath;
        this.pcmDir = Paths.get(pcmDir);
        this.timeout = Duration.ofSeconds(timeoutSeconds);
    }

    public Path decodeWebmToPcm16kMono(String streamId, Path webmPath) throws IOException {
        Files.createDirectories(pcmDir);
        Path out = pcmDir.resolve("audio-" + streamId + ".pcm").toAbsolutePath();

        List<String> cmd = new ArrayList<>();
        cmd.add(ffmpegPath);
        cmd.add("-y");
        cmd.add("-i");
        cmd.add(webmPath.toAbsolutePath().toString());
        cmd.add("-ac");
        cmd.add("1");
        cmd.add("-ar");
        cmd.add("16000");
        cmd.add("-f");
        cmd.add("s16le");
        cmd.add(out.toString());

        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.redirectErrorStream(true);

        Process p;
        try {
            p = pb.start();
        } catch (IOException e) {
            throw new IOException("ffmpeg_not_found_or_failed_to_start", e);
        }

        boolean finished;
        try {
            finished = p.waitFor(timeout.toSeconds(), TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("ffmpeg_interrupted", e);
        }

        if (!finished) {
            p.destroyForcibly();
            throw new IOException("ffmpeg_timeout");
        }

        int code = p.exitValue();
        if (code != 0) {
            throw new IOException("ffmpeg_failed_exit_code_" + code);
        }

        return out;
    }
}

