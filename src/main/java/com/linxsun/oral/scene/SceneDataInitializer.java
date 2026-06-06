package com.linxsun.oral.scene;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 初始化内置场景数据到 H2（仅在表为空时执行）。
 *
 * <p>说明：该初始化是为了保证服务“开箱可用”。后续可以增加管理端 API/后台页面来维护场景数据。</p>
 */
@Component
public class SceneDataInitializer implements ApplicationRunner {

    private final SceneRepository sceneRepository;

    public SceneDataInitializer(SceneRepository sceneRepository) {
        this.sceneRepository = sceneRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (sceneRepository.count() > 0) {
            return;
        }

        sceneRepository.saveAll(List.of(
                new SceneEntity(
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
                ),
                new SceneEntity(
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
                ),
                new SceneEntity(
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
                )
        ));
    }
}

