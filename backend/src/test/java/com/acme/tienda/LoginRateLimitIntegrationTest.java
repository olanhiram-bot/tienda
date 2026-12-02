package com.acme.tienda;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Usa umbrales cortos para no esperar un minuto. La configuracion por defecto es
 * 5 fallos en 1 minuto con 1 minuto de bloqueo.
 */
@TestPropertySource(properties = {
        "app.auth.limite.intentos=3",
        "app.auth.limite.ventana=PT10S",
        "app.auth.limite.bloqueo=PT1S"
})
class LoginRateLimitIntegrationTest extends BaseIntegrationTest {

    private static final String CREDENCIALES_MALAS = """
            {"email": "admin@tienda.local", "password": "no-es-la-password"}
            """;

    private static final String CREDENCIALES_BUENAS = """
            {"email": "admin@tienda.local", "password": "admin1234"}
            """;

    @Test
    @DisplayName("al llegar al umbral el cliente queda bloqueado y el bloqueo vence")
    void bloqueoTrasFallosYVencimiento() throws Exception {
        for (int intento = 1; intento <= 3; intento++) {
            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(CREDENCIALES_MALAS))
                    .andExpect(status().isUnauthorized());
        }

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CREDENCIALES_BUENAS))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"))
                .andExpect(jsonPath("$.error").value("DEMASIADOS_INTENTOS"));

        Thread.sleep(1200);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CREDENCIALES_BUENAS))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    @DisplayName("un login exitoso no cuenta como fallo")
    void loginExitosoNoSumaFallos() throws Exception {
        for (int intento = 1; intento <= 5; intento++) {
            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(CREDENCIALES_BUENAS))
                    .andExpect(status().isOk());
        }
    }
}
