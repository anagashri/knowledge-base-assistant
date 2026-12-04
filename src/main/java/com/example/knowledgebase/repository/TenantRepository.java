package com.example.knowledgebase.repository;

import com.example.knowledgebase.model.Tenant;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class TenantRepository {
    private final JdbcTemplate jdbcTemplate;

    public TenantRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<Tenant> findById(UUID id) {
        String sql = """
                SELECT id, name, created_at
                FROM tenants
                WHERE id = ?
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new Tenant(
                        rs.getObject("id", UUID.class),
                        rs.getString("name"),
                        rs.getTimestamp("created_at").toInstant()
                ), id
        ).stream().findFirst();
    }
}
