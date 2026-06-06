package com.linxsun.oral.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;

/**
 * 全局 CORS 配置（用于前后端联调）。
 *
 * 默认仅对 /api/** 生效，避免误开放静态资源与其它路径。
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    /**
     * 逗号分隔，例如：
     * http://localhost:5173,http://localhost:3000
     * 也可使用 *（开发环境）。
     */
    @Value("${app.cors.allowedOrigins:http://localhost:5173,http://localhost:3000}")
    private String allowedOrigins;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        String[] origins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toArray(String[]::new);

        var reg = registry.addMapping("/api/**")
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .maxAge(3600);

        // Spring 6 建议使用 allowedOriginPatterns 支持 * 与 pattern
        boolean hasWildcard = Arrays.stream(origins).anyMatch(o -> "*".equals(o));
        if (hasWildcard) {
            reg.allowedOriginPatterns("*");
        } else {
            reg.allowedOrigins(origins);
        }
    }
}

