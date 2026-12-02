package com.acme.tienda;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ProductoIntegrationTest extends BaseIntegrationTest {

    private long crearProducto(String token, String nombre, String stock) throws Exception {
        String body = mockMvc.perform(post("/api/productos")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre": "%s", "precio": 100.50, "stock": %s}
                                """.formatted(nombre, stock)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    @Test
    @DisplayName("el listado paginado respeta el tamanio de pagina")
    void listadoPaginadoRespetaElTamanio() throws Exception {
        mockMvc.perform(get("/api/productos").param("size", "2").param("page", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tamanio").value(2))
                .andExpect(jsonPath("$.contenido.length()").value(org.hamcrest.Matchers.lessThanOrEqualTo(2)));
    }

    @Test
    @DisplayName("la busqueda por nombre devuelve solo las coincidencias")
    void busquedaPorNombreDevuelveSoloCoincidencias() throws Exception {
        String nombre = "Producto Unico " + sufijo();
        crearProducto(tokenAdmin(), nombre, "3");

        mockMvc.perform(get("/api/productos").param("q", nombre))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos").value(1))
                .andExpect(jsonPath("$.contenido[0].nombre").value(nombre));
    }

    @Test
    @DisplayName("crear un producto sin token devuelve 401")
    void crearProductoSinTokenDevuelve401() throws Exception {
        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre": "Sin token", "precio": 10, "stock": 1}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("crear un producto con rol USER devuelve 403")
    void crearProductoConRolUserDevuelve403() throws Exception {
        String tokenUser = tokenUsuario("user-" + sufijo() + "@test.com");

        mockMvc.perform(post("/api/productos")
                        .header("Authorization", "Bearer " + tokenUser)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre": "Prohibido", "precio": 10, "stock": 1}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("un producto inexistente devuelve 404 con el codigo de error propio")
    void productoInexistenteDevuelve404() throws Exception {
        mockMvc.perform(get("/api/productos/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NO_ENCONTRADO"));
    }

    @Test
    @DisplayName("el PUT devuelve el mismo actualizadoEn que una lectura posterior")
    void actualizacionDevuelveActualizadoEnNuevo() throws Exception {
        String token = tokenAdmin();
        String nombre = "Timestamp " + sufijo();
        long id = crearProducto(token, nombre, "1");

        String antes = mockMvc.perform(get("/api/productos/" + id))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String actualizadoAntes = JsonPath.read(antes, "$.actualizadoEn");

        // Separacion real entre creadoEn y actualizadoEn.
        Thread.sleep(20);

        String respuestaPut = mockMvc.perform(put("/api/productos/" + id)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre": "%s", "precio": 100.50, "stock": 7}
                                """.formatted(nombre)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        String actualizadoEnRespuesta = JsonPath.read(respuestaPut, "$.actualizadoEn");

        String despues = mockMvc.perform(get("/api/productos/" + id))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String actualizadoEnRelectura = JsonPath.read(despues, "$.actualizadoEn");

        assertThat(actualizadoEnRelectura)
                .as("la relectura debe tener un timestamp nuevo")
                .isNotEqualTo(actualizadoAntes);
        assertThat(actualizadoEnRespuesta)
                .as("la respuesta del PUT no debe devolver el timestamp previo")
                .isEqualTo(actualizadoEnRelectura);
    }
}
