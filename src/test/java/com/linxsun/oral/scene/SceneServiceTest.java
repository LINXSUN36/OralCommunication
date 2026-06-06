package com.linxsun.oral.scene;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SceneServiceTest {

    @Autowired
    private SceneService sceneService;

    @Test
    void shouldContainBuiltInScenes() {
        assertTrue(sceneService.listScenes().size() >= 3);
        assertTrue(sceneService.findById("interview").isPresent());
        assertTrue(sceneService.findById("ordering").isPresent());
        assertTrue(sceneService.findById("meeting").isPresent());
    }

    @Test
    void shouldReturnEmptyWhenNotFound() {
        assertTrue(sceneService.findById("not-exist").isEmpty());
        assertTrue(sceneService.findById("").isEmpty());
        assertTrue(sceneService.findById(null).isEmpty());
    }
}

