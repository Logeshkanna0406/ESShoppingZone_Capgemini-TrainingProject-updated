package com.eshoppingzone.returns.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI returnOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("EShoppingZone - Return Service API")
                        .description("Order Returns, Refunds & Replacement Management Microservice")
                        .version("1.0.0"));
    }
}
