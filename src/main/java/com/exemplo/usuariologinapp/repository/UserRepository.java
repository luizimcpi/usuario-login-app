package com.exemplo.usuariologinapp.repository;

import java.sql.PreparedStatement;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.exemplo.usuariologinapp.model.User;

@Repository
public class UserRepository {
	
	@Autowired
    private JdbcTemplate jdbcTemplate;
    
    private RowMapper<User> userRowMapper = (rs, rowNum) -> {
        Long userId = rs.getLong("id");
        Set<String> roles = getRolesByUserId(userId);
        return new User(
            userId,
            rs.getString("username"),
            rs.getString("password"),
            rs.getString("nome"),
            rs.getString("email"),
            rs.getBoolean("enabled"),
            rs.getString("preferred_language"),
            roles
        );
    };

    private Set<String> getRolesByUserId(Long userId) {
        List<String> roles = jdbcTemplate.query(
            "SELECT r.name FROM roles r JOIN user_roles ur ON r.id = ur.role_id WHERE ur.user_id = ?",
            (rs, rowNum) -> rs.getString("name"),
            userId
        );
        return new HashSet<>(roles);
    }

    public Optional<User> findByUsername(String username) {
        List<User> users = jdbcTemplate.query("SELECT * FROM users WHERE username = ?", userRowMapper, username);
        return users.stream().findFirst();
    }

    public Optional<User> findByEmail(String email) {
        List<User> users = jdbcTemplate.query("SELECT * FROM users WHERE email = ?", userRowMapper, email);
        return users.stream().findFirst();
    }

    public void save(User user) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO users (username, password, nome, email, enabled, preferred_language) VALUES (?, ?, ?, ?, ?, ?)",
                new String[]{"id"} 
            );
            ps.setString(1, user.username());
            ps.setString(2, user.password());
            ps.setString(3, user.nome());
            ps.setString(4, user.email());
            ps.setBoolean(5, user.enabled());
            ps.setString(6, user.preferredLanguage());
            return ps;
        }, keyHolder);

        Long userId = null;
        if (keyHolder.getKey() != null) {
            userId = keyHolder.getKey().longValue();
        } else if (keyHolder.getKeys() != null) {
            Object idObj = keyHolder.getKeys().get("id");
            if (idObj == null) {
                // Tenta pegar o primeiro valor numérico
                for (Object value : keyHolder.getKeys().values()) {
                    if (value instanceof Number) {
                        idObj = value;
                        break;
                    }
                }
            }
            if (idObj != null) {
                userId = ((Number) idObj).longValue();
            }
        }
        if (userId == null) {
            throw new IllegalStateException("Não foi possível obter o ID do usuário inserido. KeyHolder: " + keyHolder.getKeys());
        }
        Long roleId = jdbcTemplate.queryForObject("SELECT id FROM roles WHERE name = 'USER'", Long.class);
        jdbcTemplate.update("INSERT INTO user_roles (user_id, role_id) VALUES (?, ?)", userId, roleId);
    }

    public void updatePreferredLanguage(Long userId, String lang) {
        jdbcTemplate.update("UPDATE users SET preferred_language = ? WHERE id = ?", lang, userId);
    }
}