package com.torneos.partido;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.hamcrest.Matchers.containsString;

import com.torneos.clasificacion.ClasificacionService;
import com.torneos.equipo.EquipoService;
import com.torneos.torneo.TorneoService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(properties = {
        "torneos.organizador.usuario=organizador_prueba",
        "torneos.organizador.clave=clave-pruebas-local"
})
@AutoConfigureMockMvc
@Transactional
class PartidosAccesoTest {

    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired FixtureService fixture;
    @Autowired ClasificacionService clasificacion;
    @Autowired EquipoService equipos;
    @Autowired TorneoService torneos;

    @Test
    void conTresEquiposLosDosPrimerosPasanDirectoALaFinal() {
        assertThatThrownBy(() -> torneos.crear("Cupo inválido", "LIGA", 9))
                .isInstanceOf(IllegalArgumentException.class);
        torneos.crear("Copa pequeña", "LIGA", 3);
        int torneoId = jdbc.queryForObject("SELECT id FROM torneo WHERE nombre = 'Copa pequeña'", Integer.class);
        for (String nombre : List.of("Alfa", "Beta", "Gamma")) {
            equipos.registrar(nombre, "Arequipa", torneoId);
        }
        torneos.cambiarEstado(torneoId, "EN_CURSO");
        assertThat(fixture.generarFixture(torneoId)).isEqualTo(3);
        fixture.listarPartidos(torneoId).forEach(partido -> fixture.registrarResultado(torneoId, partido.getId(), 0, 0));
        List<PartidoResumen> partidos = fixture.listarPartidos(torneoId);
        assertThat(partidos).hasSize(4);
        PartidoResumen finalLiguilla = partidos.get(3);
        assertThat(finalLiguilla.getFase()).isEqualTo(FasePartido.FINAL);
        assertThat(List.of(finalLiguilla.getLocalNombre(), finalLiguilla.getVisitanteNombre()))
                .containsExactly("Alfa", "Beta");
    }

    @Test
    void liguillaDeOchoClasificaYPublicaAlCampeon() throws Exception {
        for (String nombre : List.of("Norte", "Sur", "Este", "Oeste")) {
            equipos.registrar(nombre, "Arequipa", 1);
        }
        assertThatThrownBy(() -> equipos.registrar("Noveno", "Arequipa", 1))
                .isInstanceOf(IllegalStateException.class);
        jdbc.update("UPDATE torneo SET estado = 'EN_CURSO' WHERE id = 1");
        assertThat(fixture.generarFixture(1)).isEqualTo(28);
        List<PartidoResumen> liga = fixture.listarPartidos(1);
        assertThat(liga).extracting(p -> List.of(Math.min(p.getLocalId(), p.getVisitanteId()),
                Math.max(p.getLocalId(), p.getVisitanteId()))).doesNotHaveDuplicates();
        for (PartidoResumen partido : liga) {
            int golesLocal = partido.getLocalId() < partido.getVisitanteId() ? 1 : 0;
            fixture.registrarResultado(1, partido.getId(), golesLocal, 1 - golesLocal);
        }
        List<PartidoResumen> semifinales = fixture.listarPartidos(1).stream()
                .filter(partido -> partido.getFase() == FasePartido.SEMIFINAL).toList();
        assertThat(semifinales).extracting(p -> List.of(p.getLocalId(), p.getVisitanteId()))
                .containsExactly(List.of(1, 4), List.of(2, 3));
        mvc.perform(get("/clasificacion")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Semifinal 1")));
        assertThatThrownBy(() -> fixture.registrarResultado(1, semifinales.get(0).getId(), 1, 1))
                .isInstanceOf(IllegalArgumentException.class);
        semifinales.forEach(partido -> fixture.registrarResultado(1, partido.getId(), 2, 1));
        PartidoResumen finalLiguilla = fixture.listarPartidos(1).stream()
                .filter(partido -> partido.getFase() == FasePartido.FINAL).findFirst().orElseThrow();
        assertThat(List.of(finalLiguilla.getLocalId(), finalLiguilla.getVisitanteId())).containsExactly(1, 2);
        fixture.registrarResultado(1, finalLiguilla.getId(), 0, 1);
        assertThat(clasificacion.calcular(1).get(0).getPuntos()).isEqualTo(21);
        assertThat(jdbc.queryForObject("SELECT estado FROM torneo WHERE id = 1", String.class)).isEqualTo("FINALIZADO");
        mvc.perform(get("/clasificacion")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Campeón: Cienciano")));
    }

    @Test
    void consultaPublicaYMarcadorSoloConSesion() throws Exception {
        jdbc.update("UPDATE torneo SET estado = 'EN_CURSO' WHERE id = 1");
        assertThat(fixture.generarFixture(1)).isEqualTo(6);
        PartidoResumen partido = fixture.listarPartidos(1).get(0);

        for (String ruta : new String[]{"/partidos", "/clasificacion", "/equipos"}) {
            mvc.perform(get(ruta)).andExpect(status().isOk());
        }
        HttpServletRequest login = mvc.perform(get("/login")).andExpect(status().isOk())
                .andReturn().getRequest();
        MockHttpSession visitante = (MockHttpSession) login.getSession(false);
        CsrfToken token = (CsrfToken) login.getAttribute(CsrfToken.class.getName());

        mvc.perform(post("/partidos/resultado").session(visitante).param("_csrf", token.getToken())
                        .param("partidoId", String.valueOf(partido.getId())).param("torneoId", "1")
                        .param("golesLocal", "2").param("golesVisitante", "1"))
                .andExpect(redirectedUrl("http://localhost/login"));
        assertThat(fixture.listarPartidos(1).get(0).getGolesLocal()).isNull();

        MockHttpSession organizador = (MockHttpSession) mvc.perform(post("/login").session(visitante)
                        .param("_csrf", token.getToken())
                        .param("username", "organizador_prueba").param("password", "clave-pruebas-local"))
                .andExpect(redirectedUrl("/partidos"))
                .andReturn().getRequest().getSession(false);
        HttpServletRequest jornada = mvc.perform(get("/partidos").session(organizador))
                .andExpect(status().isOk()).andReturn().getRequest();
        CsrfToken tokenOrganizador = (CsrfToken) jornada.getAttribute(CsrfToken.class.getName());
        mvc.perform(post("/partidos/resultado").session(organizador).param("_csrf", tokenOrganizador.getToken())
                        .param("partidoId", String.valueOf(partido.getId())).param("torneoId", "1")
                        .param("golesLocal", "2").param("golesVisitante", "1"))
                .andExpect(redirectedUrl("/partidos?torneoId=1"));

        assertThat(fixture.generarFixture(1)).isEqualTo(6);
        assertThat(fixture.listarPartidos(1).get(0).getGolesLocal()).isEqualTo(2);
    }
}
