package com.linxsun.oral.api.scene;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 场景选择 API（MVP：先用内置静态场景；后续再接入数据库/配置化）。
 */
@RestController
@RequestMapping("/api")
public class SceneController {

    @GetMapping("/scenes")
    public List<SceneDto> listScenes() {
        return List.of(
                new SceneDto("interview", "面试", "模拟英文面试：自我介绍、项目经历、追问与压力面。"),
                new SceneDto("ordering", "点餐", "在餐厅点餐：口味偏好、过敏信息、加料与结账。"),
                new SceneDto("meeting", "会议", "会议沟通：汇报进度、提出风险、推进决议与行动项。")
        );
    }
}

