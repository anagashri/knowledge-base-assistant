package com.example.knowledgebase.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class VectorSearchService {
    private final JdbcTemplate jdbcTemplate;
    private final EmbeddingService embeddingService;

    public VectorSearchService(JdbcTemplate jdbcTemplate, EmbeddingService embeddingService) {
        this.jdbcTemplate = jdbcTemplate;
        this.embeddingService = embeddingService;
    }

    public List<RetrievedChunk> searchSimilarChunks(String question, int topK) {
        float[] questionEmbedding = embeddingService.generateEmbedding(question);

        String vectorString = Arrays.toString(questionEmbedding);

        // similarity is calculated using cosine distance operator
        // smaller distance means more similar vectors
        // larger distance means less similar vectors
        // (1 - distance) converts to similarity score for easier interpretation
        String sql = """
            SELECT
            dc.document_id,
            d.file_name,
            dc.chunk_index,
            dc.content,
            1 - (dc.embedding <=> ?::vector) AS similarity
            FROM document_chunks dc
            JOIN documents d ON dc.document_id = d.id
            ORDER BY similarity DESC
            LIMIT ?
        """;

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> new RetrievedChunk(
                        rs.getObject("document_id", UUID.class),
                        rs.getString("file_name"),
                        rs.getInt("chunk_index"),
                        rs.getString("content"),
                        rs.getDouble("similarity")
                ),
                vectorString,
                topK
        );
    }

    public record RetrievedChunk(
            UUID documentId,
            String documentName,
            int chunkIndex,
            String content,
            double similarity
    ) {}
}
