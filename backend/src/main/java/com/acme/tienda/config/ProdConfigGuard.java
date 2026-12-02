package com.acme.tienda.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;

/**
 * Guarda de arranque para el perfil `prod`.
 *
 * Spring resuelve un `${JWT_SECRET}` sin definir como el texto literal, asi que el
 * chequeo de longitud de JwtConfig no alcanza: un literal corto falla por accidente y
 * un literal largo pasaria con un secreto inventado. Esta guarda exige la variable de
 * entorno real y rechaza los valores de desarrollo.
 */
@Configuration
@Profile("prod")
public class ProdConfigGuard {

    private static final String DEV_SECRET = "dev-only-secret-change-me-0123456789abcdef";

    ProdConfigGuard(JwtProperties properties, Environment environment) {
        String desdeEntorno = environment.getProperty("JWT_SECRET");

        if (desdeEntorno == null || desdeEntorno.isBlank()) {
            throw new IllegalStateException(
                    "Falta la variable de entorno JWT_SECRET. El perfil 'prod' no tiene "
                            + "secreto por defecto: defini JWT_SECRET con 32 caracteres o mas.");
        }

        String efectivo = properties.secret();
        if (efectivo == null || efectivo.isBlank() || efectivo.startsWith("${")) {
            throw new IllegalStateException(
                    "JWT_SECRET no tiene un valor resuelto (se leyo '" + efectivo + "'). "
                            + "Definila como variable de entorno con 32 caracteres o mas.");
        }
        if (DEV_SECRET.equals(efectivo)) {
            throw new IllegalStateException(
                    "JWT_SECRET usa el secreto de desarrollo. Elegi un secreto propio de "
                            + "32 caracteres o mas antes de arrancar en 'prod'.");
        }
    }
}
