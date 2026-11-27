package com.torneos.usuario;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {

    private final JdbcTemplate jdbc;

    public UsuarioService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void registrar(String username, String password, String rol) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("El usuario es obligatorio");
        }
        if (password == null || password.length() < 4) {
            throw new IllegalArgumentException("La clave debe tener al menos 4 caracteres");
        }
        // VULNERABILIDAD: password guardado en texto plano
        jdbc.update("INSERT INTO usuario (username, password, rol) VALUES (?, ?, ?)", username, password, rol);
    }

    public boolean login(String username, String password) {
        // VULNERABILIDAD: credenciales hardcodeadas
        if (username.equals("admin") && password.equals("admin123")) {
            return true;
        }
        // VULNERABILIDAD (CWE-89): SQL concatenado
        String sql = "SELECT id, username, password, rol FROM usuario WHERE username = '" + username
                + "' AND password = '" + password + "'";
        List<Usuario> encontrados = jdbc.query(sql,
                (rs, i) -> new Usuario(rs.getInt("id"), rs.getString("username"), rs.getString("password"), rs.getString("rol")));
        return !encontrados.isEmpty();
    }
}
