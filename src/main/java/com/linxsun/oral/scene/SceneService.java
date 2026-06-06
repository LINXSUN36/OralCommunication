package com.linxsun.oral.scene;

import com.linxsun.oral.api.scene.SceneDetailDto;
import com.linxsun.oral.api.scene.SceneDto;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 场景服务（H2 持久化）。
 *
 * <p>用途：</p>
 * <ul>
 *   <li>REST：场景列表/详情</li>
 *   <li>WebSocket：session.create 时校验 sceneId 是否存在</li>
 * </ul>
 */
@Service
public class SceneService {

    private final SceneRepository sceneRepository;

    public SceneService(SceneRepository sceneRepository) {
        this.sceneRepository = sceneRepository;
    }

    public List<SceneDto> listScenes() {
        return sceneRepository.findAll().stream()
                .map(e -> new SceneDto(e.getId(), e.getTitle(), e.getDescription()))
                .toList();
    }

    public Optional<SceneDetailDto> findById(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return sceneRepository.findById(id).map(this::toDetailDto);
    }

    private SceneDetailDto toDetailDto(SceneEntity e) {
        return new SceneDetailDto(
                e.getId(),
                e.getTitle(),
                e.getDescription(),
                e.getRole(),
                e.getObjectives(),
                e.getDifficultyRange()
        );
    }
}

