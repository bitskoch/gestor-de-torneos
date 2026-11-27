package com.torneos.equipo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class EquipoControllerXssTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @BeforeEach
    void configurarMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    @DisplayName("D2: la busqueda no debe reflejar HTML sin escapar (XSS)")
    void busquedaEscapaElHtmlReflejado() throws Exception {
        String payload = "<script>alert(1)</script>";

        mockMvc.perform(get("/equipos/buscar").param("q", payload))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString(payload))));
    }

    @Test
    @DisplayName("La busqueda normal muestra el texto buscado")
    void busquedaNormalMuestraElTexto() throws Exception {
        mockMvc.perform(get("/equipos/buscar").param("q", "Alianza"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Alianza")));
    }
}
