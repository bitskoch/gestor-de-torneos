package com.torneos.equipo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class EquipoApiControllerTest {
    @Autowired
    private MockMvc mvc;

    @Test
    void listaYFiltraEquiposEnJsonSinSesion() throws Exception {
        mvc.perform(get("/api/v1/equipos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].escuela").value("Lima"))
                .andExpect(jsonPath("$[0].torneoId").value(1));

        mvc.perform(get("/api/v1/equipos").param("q", "cienciano"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nombre").value("Cienciano"));
    }

    @Test
    void listaJugadoresDelEquipoYDevuelve404SiNoExiste() throws Exception {
        mvc.perform(get("/api/v1/equipos/1/jugadores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].dorsal").value(10));

        mvc.perform(get("/api/v1/equipos/2/jugadores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mvc.perform(get("/api/v1/equipos/0/jugadores"))
                .andExpect(status().isNotFound());
    }
}
