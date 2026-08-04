package com.studycafe.config;

import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.*;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI studyCafeOpenApi() {
        return new OpenAPI().info(new Info().title("Study Cafe Management API").version("v1")
                .description("Versioned REST API for Study Cafe operations"));
    }
}
