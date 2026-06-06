package com.linxsun.oral.scene;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/**
 * 场景实体（存储于 H2；后续可替换为其它数据库）。
 */
@Entity
@Table(name = "scene")
public class SceneEntity {

    @Id
    @Column(name = "id", length = 64, nullable = false)
    private String id;

    @Column(name = "title", length = 128, nullable = false)
    private String title;

    @Column(name = "description", length = 512, nullable = false)
    private String description;

    @Column(name = "role", length = 128, nullable = false)
    private String role;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "scene_objective", joinColumns = @JoinColumn(name = "scene_id"))
    @Column(name = "objective", length = 256, nullable = false)
    private List<String> objectives = new ArrayList<>();

    @Column(name = "difficulty_range", length = 32, nullable = false)
    private String difficultyRange;

    public SceneEntity() {
    }

    public SceneEntity(String id, String title, String description, String role, List<String> objectives, String difficultyRange) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.role = role;
        this.objectives = objectives == null ? new ArrayList<>() : new ArrayList<>(objectives);
        this.difficultyRange = difficultyRange;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public List<String> getObjectives() {
        return objectives;
    }

    public void setObjectives(List<String> objectives) {
        this.objectives = objectives == null ? new ArrayList<>() : new ArrayList<>(objectives);
    }

    public String getDifficultyRange() {
        return difficultyRange;
    }

    public void setDifficultyRange(String difficultyRange) {
        this.difficultyRange = difficultyRange;
    }
}

