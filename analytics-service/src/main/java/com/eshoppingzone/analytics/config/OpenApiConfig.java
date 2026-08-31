package com.eshoppingzone.analytics.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI analyticsOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("EShoppingZone - Analytics Service API")
                        .description("Platform Analytics, Metrics & Event Aggregation Microservice")
                        .version("1.0.0"));
    }
}
