package com.eshoppingzone.cart.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI cartOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("EShoppingZone Cart Service API")
                        .description("Authoritative Shopping Cart & Pricing Microservice")
                        .version("1.0.0")
                        .contact(new Contact().name("EShoppingZone Cart Team").email("cart@eshoppingzone.com"))
                        .license(new License().name("Apache 2.0").url("http://springdoc.org")));
    }
}
