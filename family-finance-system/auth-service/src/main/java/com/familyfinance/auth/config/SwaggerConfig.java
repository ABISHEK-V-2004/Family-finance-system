package com.familyfinance.auth.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Auth Service has no secured endpoints (Requirement 3), so unlike
 * every other service's SwaggerConfig, this one deliberately defines
 * NO security scheme at all - that's what keeps every operation here
 * free of the 🔒 lock icon in Swagger UI, including when viewed through
 * the aggregated Gateway Swagger page.
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI authServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Family Finance Auth API")
                        .version("v1.0")
                        .description("Authentication APIs - registration and login")
                        .contact(new Contact().name("Family Finance Team").email("support@familyfinance.dev")));
    }
}
