package com.linxsun.oral.api.scene;

/**
 * 场景信息（用于前端场景选择）。
 */
public class SceneDto {
    private String id;
    private String name;
    private String description;

    public SceneDto() {
    }

    public SceneDto(String id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}

