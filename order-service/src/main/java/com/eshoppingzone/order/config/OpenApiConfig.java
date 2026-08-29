package com.eshoppingzone.order.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI orderOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("EShoppingZone Order Service API")
                        .description("Order Lifecycle, Payments, Delivery Assignment & Cancellation Microservice")
                        .version("1.0.0")
                        .contact(new Contact().name("EShoppingZone Orders").email("orders@eshoppingzone.com"))
                        .license(new License().name("Apache 2.0").url("http://springdoc.org")));
    }
}
