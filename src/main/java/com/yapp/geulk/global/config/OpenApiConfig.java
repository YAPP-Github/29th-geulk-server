package com.yapp.geulk.global.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    private static final String ACCESS_TOKEN = "accessToken";

    @Bean
    public OpenAPI openApi() {
        SecurityScheme accessTokenScheme = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT");

        return new OpenAPI()
                .info(new Info().title("긁? API").version("v1"))
                .components(new Components().addSecuritySchemes(ACCESS_TOKEN, accessTokenScheme))
                .addSecurityItem(new SecurityRequirement().addList(ACCESS_TOKEN));
    }
}
