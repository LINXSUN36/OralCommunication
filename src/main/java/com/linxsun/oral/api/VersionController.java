package com.linxsun.oral.api;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 版本信息接口（用于排查线上/测试环境部署的具体版本）。
 */
@RestController
@RequestMapping("/api")
public class VersionController {

    @Value("${app.version:dev}")
    private String version;

    @Value("${app.buildTime:}")
    private String buildTime;

    @GetMapping("/version")
    public Map<String, Object> version() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", "OralCommunicationTool");
        m.put("version", version);
        m.put("buildTime", buildTime);
        m.put("serverTime", Instant.now().toString());
        return m;
    }
}

