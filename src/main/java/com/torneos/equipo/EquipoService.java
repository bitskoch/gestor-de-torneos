package com.torneos.equipo;

import com.torneos.equipo.modelo.Equipo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class EquipoService implements EquipoApi {

    private static final int NOMBRE_MIN = 3;
    private static final int NOMBRE_MAX = 30;
    private static final int CIUDAD_MAX = 40;
    private static final int DORSAL_MIN = 1;
    private static final int DORSAL_MAX = 99;
    private static final int PLANTEL_MAX = 25;
    private static final Pattern NOMBRE_VALIDO = Pattern.compile("[\\p{L}\\p{M}0-9 ]+");

    private final EquipoRepository repositorio;
    private final InscripcionPolicy inscripcionPolicy;

    public EquipoService(EquipoRepository repositorio, InscripcionPolicy inscripcionPolicy) {
        this.repositorio = repositorio;
        this.inscripcionPolicy = inscripcionPolicy;
    }

    public List<Equipo> listar() {
        return repositorio.listar();
    }

    public List<Equipo> buscarPorNombre(String q) {
        return repositorio.buscarPorNombre(q);
    }

    public Optional<Equipo> buscarPorId(int id) {
        return repositorio.buscarPorId(id);
    }

    public Map<Integer, List<Jugador>> jugadoresPorEquipo(List<Equipo> equipos) {
        return repositorio.jugadoresPorEquipo(equipos);
    }

    /** Equipos como DTO para la API REST: todos, o los que coinciden con el texto buscado. */
    public List<EquipoRespuesta> listarRespuestas(String q) {
        List<Equipo> resultados = q == null || q.isBlank() ? repositorio.listar() : repositorio.buscarPorNombre(q.trim());
        return resultados.stream()
                .map(equipo -> new EquipoRespuesta(equipo.getId(), equipo.getNombre(),
                        equipo.getCiudad(), equipo.getTorneoId()))
                .toList();
    }

    public boolean existe(int equipoId) {
        return repositorio.buscarPorId(equipoId).isPresent();
    }

    /** Plantel de un equipo ordenado por dorsal (lista vacia si no tiene jugadores). */
    public List<Jugador> plantel(int equipoId) {
        return repositorio.buscarPorId(equipoId)
                .map(equipo -> repositorio.jugadoresPorEquipo(List.of(equipo)).getOrDefault(equipoId, List.<Jugador>of()))
                .orElse(List.of());
    }

    @Override
    public Map<Integer, String> nombresPorTorneo(int torneoId) {
        return repositorio.nombresPorTorneo(torneoId);
    }

    public void validarDatos(String nombre, String ciudad) {
        validarNombre(nombre);
        validarCiudad(ciudad);
    }

    private void validarNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del equipo es obligatorio");
        }
        if (nombre.length() < NOMBRE_MIN) {
            throw new IllegalArgumentException("El nombre debe tener al menos " + NOMBRE_MIN + " caracteres");
        }
        if (nombre.length() > NOMBRE_MAX) {
            throw new IllegalArgumentException("El nombre no puede superar " + NOMBRE_MAX + " caracteres");
        }
        if (!NOMBRE_VALIDO.matcher(nombre).matches()) {
            throw new IllegalArgumentException("El nombre solo admite letras, numeros y espacios");
        }
    }

    private void validarCiudad(String ciudad) {
        if (ciudad == null || ciudad.trim().isEmpty()) {
            throw new IllegalArgumentException("La escuela es obligatoria");
        }
        if (ciudad.length() > CIUDAD_MAX) {
            throw new IllegalArgumentException("La escuela no puede superar " + CIUDAD_MAX + " caracteres");
        }
    }

    /** Inscribe un equipo en un torneo y devuelve el id generado. */
    @Transactional
    public int registrar(String nombre, String ciudad, int torneoId) {
        validarDatos(nombre, ciudad);
        inscripcionPolicy.verificarPuedeInscribir(nombre, torneoId);
        return repositorio.insertar(nombre, ciudad, torneoId);
    }

    public void agregarJugador(String nombre, int dorsal, int equipoId) {
        if (equipoId < 1) {
            throw new IllegalArgumentException("El ID del equipo debe ser mayor que cero");
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del jugador es obligatorio");
        }
        if (dorsal < DORSAL_MIN || dorsal > DORSAL_MAX) {
            throw new IllegalArgumentException("El numero de camiseta debe estar entre " + DORSAL_MIN + " y " + DORSAL_MAX);
        }
        if (repositorio.dorsalEnUso(equipoId, dorsal)) {
            throw new IllegalArgumentException("El numero de camiseta ya esta en uso en el equipo");
        }
        if (repositorio.contarJugadores(equipoId) >= PLANTEL_MAX) {
            throw new IllegalStateException("El plantel ya tiene " + PLANTEL_MAX + " jugadores");
        }
        repositorio.insertarJugador(nombre, dorsal, equipoId);
    }
}
