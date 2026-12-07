package com.example.knowledgebase.service;

import jakarta.annotation.Resource;
import org.apache.tomcat.util.http.parser.TE;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.dao.TransientDataAccessResourceException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.resilience.annotation.EnableResilientMethods;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@SpringJUnitConfig(classes = VectorQueryServiceRetryTest.TestConfig.class)
@TestPropertySource(properties = {
        "app.retry.database.max-retries=2",
        "app.retry.database.initial-delay=0ms",
        "app.retry.database.multiplier=2",
        "app.retry.database.max-delay=1ms"
})
public class VectorQueryServiceRetryTest {
    private static final String SQL = "SELECT 1";
    private static final String VECTOR = "[0.1,0.2,0.3]";
    private static final UUID TENANT_ID = UUID.fromString("3f076371-9d10-4bc5-bc3b-0d2ba32a6ae0");
    private static final int TOP_K = 3;

    @Resource
    private VectorQueryService vectorQueryService;

    @Resource
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        reset(jdbcTemplate);
    }

    @Test
    void shouldRetryWhenTransientDatabaseFailureOccurs() {

        doThrow(new TransientDataAccessResourceException("Connection failed"))
                .doThrow(new TransientDataAccessResourceException("Connection timed out"))
                .doReturn(List.of())
                .when(jdbcTemplate)
                .query(eq(SQL), any(RowMapper.class), eq(VECTOR), eq(TENANT_ID), eq(TOP_K));

        List<VectorSearchService.RetrievedChunk> result =
                vectorQueryService.executeSearch(SQL, VECTOR, TENANT_ID, TOP_K);

        assertTrue(result.isEmpty());

        verify(jdbcTemplate, times(3))
                .query(eq(SQL), any(RowMapper.class), eq(VECTOR), eq(TENANT_ID), eq(TOP_K));
    }

    @Test
    void shouldNotRetryWhenPermanentDatabaseFailureOccurs() {

        doThrow(new InvalidDataAccessApiUsageException("Invalid query"))
                .when(jdbcTemplate)
                .query(eq(SQL), any(RowMapper.class), eq(VECTOR), eq(TENANT_ID), eq(TOP_K));

        assertThrows(
                InvalidDataAccessApiUsageException.class,
                () -> vectorQueryService.executeSearch(SQL, VECTOR, TENANT_ID, TOP_K)
        );

        verify(jdbcTemplate, times(1))
                .query(eq(SQL), any(RowMapper.class), eq(VECTOR), eq(TENANT_ID), eq(TOP_K));
    }

    @Test
    void shouldPropagateExceptionAfterAllRetriesAreExhausted() {

        doThrow(new TransientDataAccessResourceException("Connection failed"))
                .when(jdbcTemplate)
                .query(eq(SQL), any(RowMapper.class), eq(VECTOR), eq(TENANT_ID), eq(TOP_K));

        assertThrows(
                TransientDataAccessResourceException.class,
                () -> vectorQueryService.executeSearch(SQL, VECTOR, TENANT_ID, TOP_K)
        );

        verify(jdbcTemplate, times(3))
                .query(eq(SQL), any(RowMapper.class), eq(VECTOR), eq(TENANT_ID), eq(TOP_K));
    }

    @Configuration
    @EnableResilientMethods
    @Import(VectorQueryService.class)
    static class TestConfig {

        @Bean
        JdbcTemplate jdbcTemplate() {
            return mock(JdbcTemplate.class);
        }
    }
}
