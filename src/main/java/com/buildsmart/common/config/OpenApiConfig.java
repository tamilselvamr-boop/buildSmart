package com.buildsmart.common.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Value("${app.docs.server.dev:http://localhost:8082}")
    private String devServer;

    @Value("${app.docs.server.prod:https://api.buildsmart.com}")
    private String prodServer;

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("BuildSmart API")
                        .description(
                                "APIs for BuildSmart Construction Project Planning & Site Operations Management System. "
                                + "Modules: IAM, Project Management, Finance, Notifications, "
                                + "Resource Allocation & Workforce, Site Operations & Progress Tracking.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("BuildSmart Development Team")
                                .email("dev@buildsmart.com")
                                .url("https://buildsmart.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .addServersItem(new Server().url(devServer).description("Development Server"))
                .addServersItem(new Server().url(prodServer).description("Production Server"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("JWT Authentication. Login via POST /api/auth/login to get token. Format: Bearer {token}")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }

    @Bean
    public GroupedOpenApi iamApis() {
        return GroupedOpenApi.builder()
                .group("1 - IAM (Auth & Users)")
                .pathsToMatch("/api/auth/**", "/api/users/**", "/admin/**",
                              "/api/audit/**", "/api/password/**","/admin/audit/**")
                .build();
    }

    @Bean
    public GroupedOpenApi projectManagerApis() {
        return GroupedOpenApi.builder()
                .group("2 - Project Management")
                .pathsToMatch("/api/project-manager/projects/**", "/api/project-manager/tasks/**", "/api/milestones/**")
                .build();
    }

    @Bean
    public GroupedOpenApi resourceApis() {
        return GroupedOpenApi.builder()
                .group("3 - Resource Allocation")
                .pathsToMatch("/api/resources/**", "/api/allocations/**")
                .build();
    }

    @Bean
    public GroupedOpenApi siteOpsApis() {
        return GroupedOpenApi.builder()
                .group("4 - Site Operations")
                .pathsToMatch("/api/sitelogs/**", "/api/issues/**", "/api/resource-requests/**")
                .build();
    }

    @Bean
    public GroupedOpenApi financeApis() {
        return GroupedOpenApi.builder()
                .group("5 - Finance & Budget")
                .pathsToMatch("/api/finance/**", "/api/budgets/**",
                              "/api/expenses/**", "/api/payments/**")
                .build();
    }

    @Bean
    public GroupedOpenApi notificationApis() {
        return GroupedOpenApi.builder()
                .group("6 - Notifications")
                .pathsToMatch("/api/notifications/**")
                .build();
    }

    @Bean
    public GroupedOpenApi allApis() {
        return GroupedOpenApi.builder()
                .group("All Endpoints")
                .pathsToMatch("/api/**")
                .build();
    }
}
