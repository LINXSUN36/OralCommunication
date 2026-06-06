package com.linxsun.oral.scene;

import com.linxsun.oral.api.scene.SceneDetailDto;
import com.linxsun.oral.api.scene.SceneDto;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 场景服务（MVP：内置静态场景）。
 *
 * <p>用途：</p>
 * <ul>
 *   <li>REST：场景列表/详情</li>
 *   <li>WebSocket：session.create 时校验 sceneId 是否存在</li>
 * </ul>
 */
@Service
public class SceneService {

    private final Map<String, SceneDetailDto> scenes;

    public SceneService() {
        Map<String, SceneDetailDto> m = new LinkedHashMap<>();
        m.put("interview", new SceneDetailDto(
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
        ));
        m.put("ordering", new SceneDetailDto(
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
        ));
        m.put("meeting", new SceneDetailDto(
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
        ));
        this.scenes = Collections.unmodifiableMap(m);
    }

    public List<SceneDto> listScenes() {
        return scenes.values().stream()
                .map(d -> new SceneDto(d.getId(), d.getTitle(), d.getDescription()))
                .toList();
    }

    public Optional<SceneDetailDto> findById(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(scenes.get(id));
    }
}

