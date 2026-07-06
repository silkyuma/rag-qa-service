package com.umasharma.ragqa.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI ragQaOpenApi() {
        return new OpenAPI().info(new Info()
                .title("RAG Q&A Service")
                .description("Upload documents, ask questions, get answers grounded in your own data.")
                .version("1.0.0"));
    }
}
