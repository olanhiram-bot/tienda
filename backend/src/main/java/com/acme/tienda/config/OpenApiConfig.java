package com.acme.tienda.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    public static final String ESQUEMA_BEARER = "bearerAuth";

    @Bean
    OpenAPI apiTienda() {
        return new OpenAPI()
                .info(new Info()
                        .title("Tienda API")
                        .version("v1")
                        .description("""
                                Catalogo de productos con autenticacion JWT.

                                Las lecturas de `/api/productos` y `/api/categorias` son publicas.
                                Las escrituras requieren un token con rol ADMIN.
                                """)
                        )
                .components(new Components().addSecuritySchemes(ESQUEMA_BEARER,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Token devuelto por POST /api/auth/login")));
    }
}
