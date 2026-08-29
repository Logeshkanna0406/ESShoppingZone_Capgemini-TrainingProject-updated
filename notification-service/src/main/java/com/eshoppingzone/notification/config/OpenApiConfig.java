package com.eshoppingzone.notification.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI notificationOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("EShoppingZone Notification Service API")
                        .description("RabbitMQ Event-Driven Customer Notification Center Microservice")
                        .version("1.0.0")
                        .contact(new Contact().name("EShoppingZone Alerts").email("alerts@eshoppingzone.com"))
                        .license(new License().name("Apache 2.0").url("http://springdoc.org")));
    }
}
