# OralCommunicationTool

一个用于英文口语练习的后端服务（Spring Boot），提供：
- REST API：健康检查、场景列表/详情
- WebSocket：`/realtime` 语音分片上传（调试落盘）与基础事件协议
- OpenAPI/Swagger：接口文档（`/swagger-ui`）

## 快速开始

### 环境要求
- JDK 17+
- Maven 3.8+
- （可选）FFmpeg：用于将落盘的 `.webm` 解码成 `PCM(16k/mono)` 方便后续对接 ASR

### 启动
```bash
mvn spring-boot:run
```

默认端口：`8080`

### 常用地址
- 健康检查：`GET http://localhost:8080/api/health`
- Swagger UI：`http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON：`http://localhost:8080/v3/api-docs`
- 场景列表：`GET http://localhost:8080/api/scenes`
- 场景详情：`GET http://localhost:8080/api/scenes/{id}`
- H2 Console（开发调试）：`http://localhost:8080/h2-console`（JDBC URL 默认 `jdbc:h2:mem:oral`）

## /realtime WebSocket 最小协议（MVP）

连接：`ws://localhost:8080/realtime`

### 1) 创建会话
客户端发送（文本帧）：
```json
{"type":"session.create","requestId":"r1","payload":{"sceneId":"interview","difficulty":"A2"}}
```
服务端返回（文本帧）：
```json
{"type":"server.ack","requestId":"r1","payload":{"sessionId":"..."}}
```

### 2) 开始音频
客户端发送（文本帧）：
```json
{"type":"audio.start","requestId":"r2","payload":{"codec":"opus","container":"webm","sampleRate":48000,"channels":1,"chunkMs":200}}
```
服务端返回：
```json
{"type":"server.audio.started","requestId":"r2","payload":{"streamId":"..."}}
```

> 低延迟模式（推荐后续接入流式 ASR）：客户端直接推 PCM（s16le/16k/mono），无需等待录完也无需 FFmpeg：
> ```json
> {"type":"audio.start","requestId":"r2","payload":{"codec":"pcm_s16le","container":"pcm","sampleRate":16000,"channels":1,"chunkMs":20}}
> ```

### 3) 发送音频分片（二进制帧）
二进制帧格式：
- 前 4 字节：`int32 seq`（大端序，Java `ByteBuffer.getInt()` 默认）
- 后续：音频原始 bytes（`container=webm` 时为 webm/opus 分片；`container=pcm` 时为 PCM s16le 原始 bytes）

服务端每收到一帧，会返回（文本帧）：
```json
{"type":"server.audio.ack","payload":{"seq":123,"receivedBytes":4567}}
```

### 4) 结束音频
客户端发送（文本帧）：
```json
{"type":"audio.stop","requestId":"r3","payload":{"reason":"user_stop"}}
```
服务端可能依次返回：
- `server.audio.saved`：已将收到的音频分片原样落盘为 `.webm`
- `server.audio.pcm.saved`：
  - `container=webm`：若 FFmpeg 可用，已解码为 `.pcm`（16k/mono/s16le）
  - `container=pcm`：已将收到的 PCM 分片流式落盘为 `.pcm`（无需 FFmpeg）
- `server.audio.stopped`

## 配置项（application.yml）
- H2 数据库（默认内存库）：
  - `spring.datasource.url`：默认 `jdbc:h2:mem:oral`
  - `spring.h2.console.enabled`：默认 `true`，路径 `/h2-console`
- `realtime.audioDumpDir`：webm 落盘目录（默认 `./tmp/audio-dumps`）
- `realtime.audioDumpMaxBytes`：单次会话最大缓存字节数（默认 10MB）
- `realtime.ffmpegPath`：ffmpeg 命令路径（默认 `ffmpeg`）
- `realtime.ffmpegTimeoutSeconds`：解码超时秒数（默认 `10`）
- `realtime.pcmDumpDir`：pcm 落盘目录（默认 `./tmp/audio-pcm`，用于 webm->pcm 解码结果以及 pcm 流式落盘）

## 参与贡献
建议保持「每个 PR 只做一件事」，便于 review 与回滚：
1. Fork 本仓库
2. 新建 `feat-xxx` 分支
3. 提交代码
4. 创建 Pull Request
