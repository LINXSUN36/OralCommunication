# OralCommunicationTool

A backend service for English oral communication practice (Spring Boot), providing:
- REST APIs: health check, scene list/detail
- WebSocket `/realtime`: audio chunk upload (debug dump) + minimal event protocol
- OpenAPI/Swagger: API docs (`/swagger-ui`)

## Quick Start

### Requirements
- JDK 17+
- Maven 3.8+
- (Optional) FFmpeg: decode dumped `.webm` into `PCM(16k/mono)` for future ASR integration

### Run
```bash
mvn spring-boot:run
```

Default port: `8080`

### Useful URLs
- Health: `GET http://localhost:8080/api/health`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Scenes: `GET http://localhost:8080/api/scenes`
- Scene detail: `GET http://localhost:8080/api/scenes/{id}`
- H2 Console (dev only): `http://localhost:8080/h2-console` (default JDBC URL: `jdbc:h2:mem:oral`)

## /realtime WebSocket Minimal Protocol (MVP)

Connect: `ws://localhost:8080/realtime`

### 1) Create session
Client (text frame):
```json
{"type":"session.create","requestId":"r1","payload":{"sceneId":"interview","difficulty":"A2"}}
```
Server:
```json
{"type":"server.ack","requestId":"r1","payload":{"sessionId":"..."}}
```

### 2) Start audio
Client:
```json
{"type":"audio.start","requestId":"r2","payload":{"codec":"opus","container":"webm","sampleRate":48000,"channels":1,"chunkMs":200}}
```
Server:
```json
{"type":"server.audio.started","requestId":"r2","payload":{"streamId":"..."}}
```

> Low-latency mode (recommended for future streaming ASR): client pushes raw PCM (s16le/16k/mono). No need to wait for full recording and no FFmpeg required:
> ```json
> {"type":"audio.start","requestId":"r2","payload":{"codec":"pcm_s16le","container":"pcm","sampleRate":16000,"channels":1,"chunkMs":20}}
> ```

### 3) Send audio chunk (binary frame)
Binary frame format:
- First 4 bytes: `int32 seq` (big-endian, Java `ByteBuffer.getInt()` default)
- Remaining bytes: raw audio bytes (`container=webm`: webm/opus fragment; `container=pcm`: PCM s16le bytes)

Server ACK (text frame):
```json
{"type":"server.audio.ack","payload":{"seq":123,"receivedBytes":4567}}
```

### 4) Stop audio
Client:
```json
{"type":"audio.stop","requestId":"r3","payload":{"reason":"user_stop"}}
```
Server may return:
- `server.audio.saved`: dumped `.webm`
- `server.audio.pcm.saved`:
  - `container=webm`: decoded `.pcm` if FFmpeg is available
  - `container=pcm`: PCM chunks are dumped progressively (no FFmpeg required)
- `server.audio.stopped`

## Config (application.yml)
- H2 database (in-memory by default):
  - `spring.datasource.url` (default `jdbc:h2:mem:oral`)
  - `spring.h2.console.enabled` (default `true`, path `/h2-console`)
- `realtime.audioDumpDir` (default `./tmp/audio-dumps`)
- `realtime.audioDumpMaxBytes` (default `10MB`)
- `realtime.ffmpegPath` (default `ffmpeg`)
- `realtime.ffmpegTimeoutSeconds` (default `10`)
- `realtime.pcmDumpDir` (default `./tmp/audio-pcm`, used for both webm->pcm decode output and pcm streaming dump)

## Contribution
Please keep PRs small and focused (one PR = one change):
1. Fork the repository
2. Create a `feat-xxx` branch
3. Commit your code
4. Create a Pull Request
