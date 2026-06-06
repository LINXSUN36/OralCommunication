package com.linxsun.oral.api.scene;

import java.util.List;

/**
 * 场景详情（用于进入会话前展示“目标/角色/建议难度”等信息）。
 *
 * MVP：先使用内置静态数据；后续可扩展为数据库/配置化。
 */
public class SceneDetailDto {
    private String id;
    private String name;
    private String description;
    private String assistantRole;
    private List<String> objectives;
    private String recommendedDifficulty;

    public SceneDetailDto() {
    }

    public SceneDetailDto(
            String id,
            String name,
            String description,
            String assistantRole,
            List<String> objectives,
            String recommendedDifficulty
    ) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.assistantRole = assistantRole;
        this.objectives = objectives;
        this.recommendedDifficulty = recommendedDifficulty;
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

    public String getAssistantRole() {
        return assistantRole;
    }

    public void setAssistantRole(String assistantRole) {
        this.assistantRole = assistantRole;
    }

    public List<String> getObjectives() {
        return objectives;
    }

    public void setObjectives(List<String> objectives) {
        this.objectives = objectives;
    }

    public String getRecommendedDifficulty() {
        return recommendedDifficulty;
    }

    public void setRecommendedDifficulty(String recommendedDifficulty) {
        this.recommendedDifficulty = recommendedDifficulty;
    }
}

