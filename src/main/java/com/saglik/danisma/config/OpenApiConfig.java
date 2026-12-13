package com.saglik.danisma.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger UI: http://localhost:8081/swagger-ui.html
 * Sağ üstteki "Authorize" düğmesine /api/auth/login'den alınan token yapıştırılır
 * (başına "Bearer " yazmadan).
 */
@Configuration
public class OpenApiConfig {

    private static final String JWT = "bearerAuth";

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Online Sağlık Danışmanlık API")
                        .version("1.0")
                        .description("""
                                Randevu sistemi REST API'si.

                                1. **POST /api/auth/login** ile giriş yapın (ör. burak.koc@gmail.com / Sifre123!)
                                2. Dönen `token` değerini sağ üstteki **Authorize** düğmesine yapıştırın
                                3. Korumalı uçları deneyin
                                """))
                .components(new Components().addSecuritySchemes(JWT, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(JWT));
    }
}
