package com.example.knowledgebase.repository;

import com.example.knowledgebase.model.Tenant;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class TenantRepositoryTest {
    private final JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);

    private final TenantRepository tenantRepository =
            new TenantRepository(jdbcTemplate);

    @Test
    void shouldFindTenantById() {
        UUID tenantId = UUID.randomUUID();

        Tenant tenant = new Tenant(
                tenantId,
                "Engineering",
                Instant.now()
        );

        when(jdbcTemplate.query(
                anyString(),
                any(RowMapper.class),
                eq(tenantId)
        )).thenReturn(List.of(tenant));

        Optional<Tenant> result = tenantRepository.findById(tenantId);

        assertTrue(result.isPresent());
        assertEquals(tenantId, result.get().getId());
        assertEquals("Engineering", result.get().getName());
    }

    @Test
    void shouldReturnEmptyWhenTenantDoesNotExist() {
        UUID tenantId = UUID.randomUUID();

        when(jdbcTemplate.query(
                anyString(),
                any(RowMapper.class),
                eq(tenantId)
        )).thenReturn(List.of());

        Optional<Tenant> result = tenantRepository.findById(tenantId);

        assertTrue(result.isEmpty());
    }
}
