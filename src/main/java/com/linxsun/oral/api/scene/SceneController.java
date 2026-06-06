package com.linxsun.oral.api.scene;

import com.linxsun.oral.scene.SceneService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

/**
 * 场景选择 API（MVP：先用内置静态场景；后续再接入数据库/配置化）。
 */
@RestController
@RequestMapping("/api")
public class SceneController {

    private final SceneService sceneService;

    public SceneController(SceneService sceneService) {
        this.sceneService = sceneService;
    }

    @GetMapping("/scenes")
    public List<SceneDto> listScenes() {
        return sceneService.listScenes();
    }

    @GetMapping("/scenes/{id}")
    public SceneDetailDto getScene(@PathVariable("id") String id) {
        return sceneService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "scene_not_found"));
    }
}

