package com.torneos.usuario;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService implements UserDetailsService {

    private final JdbcTemplate jdbc;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(JdbcTemplate jdbc, PasswordEncoder passwordEncoder) {
        this.jdbc = jdbc;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        return jdbc.query("SELECT username, password, rol FROM usuario WHERE username = ?",
                (rs, row) -> User.withUsername(rs.getString("username"))
                        .password(rs.getString("password"))
                        .roles(rs.getString("rol"))
                        .build(), username)
                .stream()
                .findFirst()
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));
    }

    public void crearOrganizadorSiFalta(String username, String password) {
        Integer registrados = jdbc.queryForObject(
                "SELECT COUNT(*) FROM usuario WHERE username = ?", Integer.class, username);
        if (registrados == 0) {
            jdbc.update("INSERT INTO usuario (username, password, rol) VALUES (?, ?, ?)",
                    username, passwordEncoder.encode(password), "ORGANIZADOR");
        }
    }
}
