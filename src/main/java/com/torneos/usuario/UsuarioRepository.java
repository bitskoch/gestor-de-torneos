package com.torneos.usuario;

import com.torneos.usuario.modelo.Usuario;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Capa de persistencia del modulo Usuario: todo el SQL de la tabla usuario vive aqui.
 */
@Repository
public class UsuarioRepository {

    private final JdbcTemplate jdbc;

    public UsuarioRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Usuario> buscarPorUsername(String username) {
        return jdbc.query("SELECT id, username, password, rol FROM usuario WHERE username = ?",
                (rs, row) -> new Usuario(rs.getInt("id"), rs.getString("username"),
                        rs.getString("password"), rs.getString("rol")),
                username).stream().findFirst();
    }

    public boolean existe(String username) {
        Integer registrados = jdbc.queryForObject(
                "SELECT COUNT(*) FROM usuario WHERE username = ?", Integer.class, username);
        return registrados != null && registrados > 0;
    }

    public void insertar(String username, String passwordHash, String rol) {
        jdbc.update("INSERT INTO usuario (username, password, rol) VALUES (?, ?, ?)", username, passwordHash, rol);
    }
}
