package com.linxsun.oral.scene;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SceneServiceTest {

    @Test
    void shouldContainBuiltInScenes() {
        SceneService sceneService = new SceneService();

        assertTrue(sceneService.listScenes().size() >= 3);
        assertTrue(sceneService.findById("interview").isPresent());
        assertTrue(sceneService.findById("ordering").isPresent());
        assertTrue(sceneService.findById("meeting").isPresent());
    }

    @Test
    void shouldReturnEmptyWhenNotFound() {
        SceneService sceneService = new SceneService();

        assertTrue(sceneService.findById("not-exist").isEmpty());
        assertTrue(sceneService.findById("").isEmpty());
        assertTrue(sceneService.findById(null).isEmpty());
    }
}

