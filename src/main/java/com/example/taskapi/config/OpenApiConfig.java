package com.example.taskapi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI taskApi() {
        return new OpenAPI().info(new Info()
                .title("Task API Week-03")
                .version("0.3.0")
                .description("MyBatis-Plus + MySQL：Project/Task CRUD、分页、条件查询、事务"));
    }
}
