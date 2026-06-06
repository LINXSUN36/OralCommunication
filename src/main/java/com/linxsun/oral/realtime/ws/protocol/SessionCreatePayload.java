package com.linxsun.oral.realtime.ws.protocol;

import jakarta.validation.constraints.NotBlank;

/**
 * 客户端发起会话创建：type=session.create
 */
public class SessionCreatePayload {
    @NotBlank
    private String sceneId;

    private String difficulty;

    public String getSceneId() {
        return sceneId;
    }

    public void setSceneId(String sceneId) {
        this.sceneId = sceneId;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }
}

