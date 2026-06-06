package com.linxsun.oral.api.scene;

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

    @GetMapping("/scenes")
    public List<SceneDto> listScenes() {
        return List.of(
                new SceneDto("interview", "面试", "模拟英文面试：自我介绍、项目经历、追问与压力面。"),
                new SceneDto("ordering", "点餐", "在餐厅点餐：口味偏好、过敏信息、加料与结账。"),
                new SceneDto("meeting", "会议", "会议沟通：汇报进度、提出风险、推进决议与行动项。")
        );
    }

    @GetMapping("/scenes/{id}")
    public SceneDetailDto getScene(@PathVariable("id") String id) {
        return switch (id) {
            case "interview" -> new SceneDetailDto(
                    "interview",
                    "面试",
                    "模拟英文面试：自我介绍、项目经历、追问与压力面。",
                    "面试官（招聘方）",
                    List.of(
                            "用 30-60 秒完成自我介绍",
                            "清晰描述一个项目（背景-行动-结果）",
                            "面对追问时给出结构化回答"
                    ),
                    "A2-B1"
            );
            case "ordering" -> new SceneDetailDto(
                    "ordering",
                    "点餐",
                    "在餐厅点餐：口味偏好、过敏信息、加料与结账。",
                    "服务员（餐厅）",
                    List.of(
                            "准确表达菜品/口味/忌口",
                            "能进行确认与更改（repeat/confirm/modify）",
                            "完成结账与道别"
                    ),
                    "A1-A2"
            );
            case "meeting" -> new SceneDetailDto(
                    "meeting",
                    "会议",
                    "会议沟通：汇报进度、提出风险、推进决议与行动项。",
                    "会议主持人/同事",
                    List.of(
                            "简要汇报进度（what/so what/next）",
                            "提出风险并给出备选方案",
                            "对行动项进行确认（owner/date）"
                    ),
                    "B1-B2"
            );
            default -> throw new ResponseStatusException(NOT_FOUND, "scene_not_found");
        };
    }
}

