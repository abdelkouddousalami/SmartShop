package org.example.smartshop.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("SmartShop API")
                        .version("1.0")
                        .description("API de gestion commerciale pour MicroTech Maroc")
                        .contact(new Contact()
                                .name("MicroTech Maroc")
                                .email("contact@microtech.ma")));
    }
}