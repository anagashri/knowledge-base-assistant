package com.example.knowledgebase.service;

import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class VectorSearchService {
    private final EmbeddingService embeddingService;

    private final VectorQueryService vectorQueryService;

    public VectorSearchService(EmbeddingService embeddingService, VectorQueryService vectorQueryService) {
        this.embeddingService = embeddingService;
        this.vectorQueryService = vectorQueryService;
    }

    public List<RetrievedChunk> searchSimilarChunks(String question, int topK, UUID tenantId) {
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
            WHERE d.tenant_id = ?
            ORDER BY similarity DESC
            LIMIT ?
        """;

        return vectorQueryService.executeSearch(
                sql,
                vectorString,
                tenantId,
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
