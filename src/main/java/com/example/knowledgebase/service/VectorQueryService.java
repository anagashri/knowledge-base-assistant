package com.example.knowledgebase.service;

import org.springframework.dao.TransientDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class VectorQueryService {
    private final JdbcTemplate jdbcTemplate;

    public VectorQueryService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Retryable(
            includes = TransientDataAccessException.class,
            maxRetriesString = "${app.retry.database.max-retries}",
            delayString = "${app.retry.database.initial-delay}",
            multiplierString = "${app.retry.database.multiplier}",
            maxDelayString = "${app.retry.database.max-delay}"
    )
    public List<VectorSearchService.RetrievedChunk> executeSearch(
            String sql,
            String vectorString,
            UUID tenantId,
            int topK
    ) {
        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> new VectorSearchService.RetrievedChunk(
                        rs.getObject("document_id", UUID.class),
                        rs.getString("file_name"),
                        rs.getInt("chunk_index"),
                        rs.getString("content"),
                        rs.getDouble("similarity")
                ),
                vectorString,
                tenantId,
                topK
        );
    }
}
