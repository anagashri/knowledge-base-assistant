package com.example.knowledgebase.repository;

import com.example.knowledgebase.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

@Repository
public class UserRepository {
    private final JdbcTemplate jdbcTemplate;

    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<User> findByEmailAndTenantId(
            String email, UUID tenantId
    ) {
        String sql = """
                SELECT id, tenant_id, email, password_hash, role, created_at
                FROM users
                WHERE email = ? AND tenant_id = ?
                """;

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> new User(
                        rs.getObject("id", UUID.class),
                        rs.getObject("tenant_id", UUID.class),
                        rs.getString("email"),
                        rs.getString("password_hash"),
                        rs.getString("role"),
                        rs.getTimestamp("created_at").toInstant()
                ),
                email,
                tenantId
        ).stream().findFirst();
    }

    public void save(User user) {
        String sql = """
            INSERT INTO users (
                id,
                tenant_id,
                email,
                password_hash,
                role,
                created_at
            )
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        jdbcTemplate.update(
                sql,
                user.getId(),
                user.getTenantId(),
                user.getEmail(),
                user.getPasswordHash(),
                user.getRole(),
                user.getCreatedAt().atOffset(ZoneOffset.UTC)
        );
    }
}
