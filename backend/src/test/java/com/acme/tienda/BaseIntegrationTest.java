package com.acme.tienda;

import com.jayway.jsonpath.JsonPath;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Base de los tests de integracion.
 *
 * Levanta un Postgres real con Testcontainers y apunta el DataSource ahi, asi que
 * Flyway y las migraciones corren igual que en produccion. No usa @ServiceConnection:
 * Testcontainers 2.0.5 ya no trae integracion JUnit, y @DynamicPropertySource es
 * explicito y no depende de magia del contexto de test.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "app.imagenes.directorio=target/test-uploads")
public abstract class BaseIntegrationTest {

    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:18-alpine");

    static {
        POSTGRES.start();
    }

    @DynamicPropertySource
    static void datasourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    protected MockMvc mockMvc;

    /** Token del admin que crea el DataSeeder (admin@tienda.local / admin1234). */
    protected String tokenAdmin() throws Exception {
        return token("/api/auth/login", """
                {"email": "admin@tienda.local", "password": "admin1234"}
                """);
    }

    /** Registra un usuario nuevo y devuelve su token (rol USER). */
    protected String tokenUsuario(String email) throws Exception {
        return token("/api/auth/register", """
                {"email": "%s", "password": "secret12345", "nombre": "Usuario Test"}
                """.formatted(email));
    }

    private String token(String path, String cuerpo) throws Exception {
        String body = mockMvc.perform(post(path)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    /** Sufijo unico para no chocar con los datos del seeder entre tests. */
    protected static String sufijo() {
        return Long.toHexString(System.nanoTime());
    }
}
