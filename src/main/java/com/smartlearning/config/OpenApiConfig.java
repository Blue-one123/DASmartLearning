package com.smartlearning.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.Components;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI/Swagger Configuration
 * Provides comprehensive API documentation for the Smart Learning System
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI smartLearningOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Smart Learning System API")
                        .description("API Documentation for Question Bank Management System - " +
                                "Hệ thống quản lý ngân hàng câu hỏi với đáp án chi tiết, " +
                                "thống kê và tạo đề tự động")
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("Smart Learning Team")
                                .email("support@smartlearning.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Development Server"),
                        new Server()
                                .url("https://api.smartlearning.com")
                                .description("Production Server")))
                .components(new Components()
                        .addSecuritySchemes("bearer-jwt", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("JWT token for authentication. " +
                                        "Login via /api/auth/login to obtain token.")))
                .addSecurityItem(new SecurityRequirement().addList("bearer-jwt"));
    }
}
