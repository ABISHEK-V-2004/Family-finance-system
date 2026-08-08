package com.familyfinance.family.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Global "bearerAuth" requirement -> every endpoint shows the lock icon
 * in Swagger UI (Requirement 4), and the "Authorize" button lets you
 * paste the JWT obtained from auth-service once for the whole page.
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI familyServiceOpenAPI() {
        final String schemeName = "bearerAuth";
        return new OpenAPI()
                .info(new Info()
                        .title("Family Finance Family API")
                        .version("v1.0")
                        .description("Family member management APIs")
                        .contact(new Contact().name("Family Finance Team").email("support@familyfinance.dev")))
                .addSecurityItem(new SecurityRequirement().addList(schemeName))
                .components(new Components()
                        .addSecuritySchemes(schemeName, new SecurityScheme()
                                .name(schemeName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
