package com.torneos;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Practica 8 - Pruebas de la API REST con autenticacion JWT sin estado.
 */
@SpringBootTest(properties = {
        "torneos.organizador.usuario=organizador_api",
        "torneos.organizador.clave=clave-api-pruebas-1234"
})
@AutoConfigureMockMvc
@Transactional
class ApiRestJwtTest {

    private static final String JSON = MediaType.APPLICATION_JSON_VALUE;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    private String iniciarSesion() throws Exception {
        String respuesta = mvc.perform(post("/api/v1/auth/login").contentType(JSON)
                        .content("{\"username\":\"organizador_api\",\"password\":\"clave-api-pruebas-1234\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn().getResponse().getContentAsString();
        JsonNode nodo = json.readTree(respuesta);
        return nodo.get("token").asText();
    }

    @Test
    void loginConCredencialesInvalidasDevuelve401() throws Exception {
        mvc.perform(post("/api/v1/auth/login").contentType(JSON)
                        .content("{\"username\":\"organizador_api\",\"password\":\"incorrecta\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void crearTorneoSinTokenDevuelve401() throws Exception {
        mvc.perform(post("/api/v1/torneos").contentType(JSON)
                        .content("{\"nombre\":\"Copa API\",\"tipo\":\"LIGA\",\"maxEquipos\":4}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenInvalidoDevuelve401() throws Exception {
        mvc.perform(post("/api/v1/torneos").contentType(JSON)
                        .header("Authorization", "Bearer token.invalido.xyz")
                        .content("{\"nombre\":\"Copa API\",\"tipo\":\"LIGA\",\"maxEquipos\":4}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void lasLecturasSonPublicasYNoCreanSesion() throws Exception {
        mvc.perform(get("/api/v1/torneos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].estado").exists());
        mvc.perform(get("/api/v1/torneos/1/clasificacion"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tabla", hasSize(4)));
        mvc.perform(get("/api/v1/torneos/1/partidos"))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist("Set-Cookie"));
    }

    @Test
    void organizadorCreaTorneoInscribeEquiposYGeneraElFixture() throws Exception {
        String token = iniciarSesion();
        String creado = mvc.perform(post("/api/v1/torneos").contentType(JSON)
                        .header("Authorization", "Bearer " + token)
                        .content("{\"nombre\":\"Copa API\",\"tipo\":\"LIGA\",\"maxEquipos\":4}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/torneos/")))
                .andExpect(jsonPath("$.id", greaterThan(0)))
                .andReturn().getResponse().getContentAsString();
        int torneoId = json.readTree(creado).get("id").asInt();

        for (String nombre : new String[]{"Equipo API A", "Equipo API B"}) {
            mvc.perform(post("/api/v1/equipos").contentType(JSON)
                            .content("{\"nombre\":\"" + nombre + "\",\"escuela\":\"Arequipa\",\"torneoId\":" + torneoId + "}"))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.torneoId").value(torneoId));
        }
        mvc.perform(post("/api/v1/equipos").contentType(JSON)
                        .content("{\"nombre\":\"EQUIPO API A\",\"escuela\":\"Cusco\",\"torneoId\":" + torneoId + "}"))
                .andExpect(status().isBadRequest());

        mvc.perform(post("/api/v1/torneos/" + torneoId + "/estado").contentType(JSON)
                        .header("Authorization", "Bearer " + token).content("{\"estado\":\"EN_CURSO\"}"))
                .andExpect(status().isOk());
        mvc.perform(post("/api/v1/torneos/" + torneoId + "/partidos/generar")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.partidos").value(1));
        mvc.perform(get("/api/v1/torneos/" + torneoId + "/partidos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].fase").value("LIGUILLA"));
    }

    @Test
    void cupoInvalidoDevuelve400ConMensaje() throws Exception {
        String token = iniciarSesion();
        mvc.perform(post("/api/v1/torneos").contentType(JSON)
                        .header("Authorization", "Bearer " + token)
                        .content("{\"nombre\":\"Copa grande\",\"tipo\":\"LIGA\",\"maxEquipos\":9}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("cupo")));
    }

    @Test
    void jugadorEnEquipoInexistenteDevuelve404() throws Exception {
        mvc.perform(post("/api/v1/equipos/0/jugadores").contentType(JSON)
                        .content("{\"nombre\":\"Fantasma\",\"dorsal\":9}"))
                .andExpect(status().isNotFound());
    }
}
