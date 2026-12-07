package com.example.knowledgebase.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class VectorSearchServiceTest {
    @Mock
    private EmbeddingService embeddingService;
    @Mock
    private VectorQueryService vectorQueryService;
    @InjectMocks
    private VectorSearchService vectorSearchService;

    @Test
    void shouldPassTenantIdToVectorQueryService() {

        String question = "What is the leave policy?";
        UUID tenantId = UUID.randomUUID();
        int topK = 3;

        float[] embedding = {0.1f, 0.2f, 0.3f};
        String vectorString = Arrays.toString(embedding);

        when(embeddingService.generateEmbedding(question))
                .thenReturn(embedding);

        when(vectorQueryService.executeSearch(
                anyString(),
                eq(vectorString),
                eq(tenantId),
                eq(topK)
        )).thenReturn(List.of());

        List<VectorSearchService.RetrievedChunk> result =
                vectorSearchService.searchSimilarChunks(
                        question, topK, tenantId);

        assertNotNull(result);

        verify(vectorQueryService).executeSearch(
                anyString(),
                eq(vectorString),
                eq(tenantId),
                eq(topK)
        );
    }

    @Test
    void shouldGenerateEmbeddingFromQuestion() {

        String question = "What is the leave policy?";
        UUID tenantId = UUID.randomUUID();
        int topK = 3;

        float[] embedding = {0.1f, 0.2f, 0.3f};

        when(embeddingService.generateEmbedding(question))
                .thenReturn(embedding);

        when(vectorQueryService.executeSearch(
                anyString(),
                anyString(),
                eq(tenantId),
                eq(topK)
        )).thenReturn(List.of());

        vectorSearchService.searchSimilarChunks(question, topK, tenantId);

        verify(embeddingService, times(1))
                .generateEmbedding(question);
    }

    @Test
    void shouldIncludeTenantFilterInSqlQuery() {

        UUID tenantId = UUID.randomUUID();

        when(embeddingService.generateEmbedding(anyString()))
                .thenReturn(new float[]{0.1f, 0.2f, 0.3f});

        when(vectorQueryService.executeSearch(
                anyString(),
                anyString(),
                eq(tenantId),
                eq(3)
        )).thenReturn(List.of());

        vectorSearchService.searchSimilarChunks(
                "What is the leave policy?", 3, tenantId);

        ArgumentCaptor<String> sqlCaptor =
                ArgumentCaptor.forClass(String.class);

        verify(vectorQueryService).executeSearch(
                sqlCaptor.capture(),
                anyString(),
                eq(tenantId),
                eq(3)
        );

        assertTrue(sqlCaptor.getValue().contains("WHERE d.tenant_id = ?"));
    }
}
