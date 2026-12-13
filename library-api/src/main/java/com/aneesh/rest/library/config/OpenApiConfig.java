package com.aneesh.rest.library.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI libraryOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Library API")
                .version("2.0")
                .description("Companion API for Mastering RESTful Web Services with Spring Boot, 2nd edition"));
    }
}
