package com.linxsun.oral.realtime.audio;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class AudioDumpServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldOpenAndWritePcmStream() throws Exception {
        Path webmDir = tempDir.resolve("webm");
        Path pcmDir = tempDir.resolve("pcm");

        AudioDumpService svc = new AudioDumpService(webmDir.toString(), pcmDir.toString(), 1024 * 1024);

        AudioDumpService.PcmStream stream = svc.openPcmStream("s1");
        try (OutputStream out = stream.outputStream()) {
            out.write(new byte[]{1, 2, 3, 4});
        }

        assertTrue(Files.exists(stream.path()));
        assertEquals(4, Files.size(stream.path()));
    }
}

