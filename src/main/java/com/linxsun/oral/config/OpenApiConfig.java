package com.linxsun.oral.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "OralCommunicationTool API",
                version = "v1",
                description = "Backend APIs for OralCommunicationTool"
        )
)
public class OpenApiConfig {
}

