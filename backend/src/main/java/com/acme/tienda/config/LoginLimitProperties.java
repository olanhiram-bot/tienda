package com.acme.tienda.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * Umbrales del limitador de intentos de login.
 *
 * Configurables para que los tests puedan usar ventanas cortas sin esperar un minuto.
 */
@ConfigurationProperties(prefix = "app.auth.limite")
public record LoginLimitProperties(Integer intentos, Duration ventana, Duration bloqueo) {

    public LoginLimitProperties {
        intentos = (intentos == null || intentos <= 0) ? 5 : intentos;
        ventana = (ventana == null) ? Duration.ofMinutes(1) : ventana;
        bloqueo = (bloqueo == null) ? Duration.ofMinutes(1) : bloqueo;
    }
}
