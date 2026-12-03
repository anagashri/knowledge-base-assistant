package com.example.knowledgebase.service;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class DocumentIngestionServiceTest {

    @Test
    void shouldGenerateEmbeddingForEachChunk() {
        TextChunkingService chunkingService = new TextChunkingService();
        EmbeddingService embeddingService = mock(EmbeddingService.class);

        when(embeddingService.generateEmbedding(anyString()))
                .thenReturn(new float[384]);

        DocumentIngestionService ingestionService =
                new DocumentIngestionService(chunkingService, embeddingService);

        String text = "A".repeat(2500);

        List<DocumentIngestionService.EmbeddedChunk> result =
                ingestionService.processDocument(text);

        assertEquals(3, result.size());
        assertEquals(0, result.get(0).chunkIndex());  //0-999 (1000)
        assertEquals(1, result.get(1).chunkIndex());  //850-1849 (1000)
        assertEquals(2, result.get(2).chunkIndex());  //1700-2499 (800)

        for(var chunk : result) {
            assertNotNull(chunk.content());
            assertEquals(384, chunk.embedding().length);
        }

        verify(embeddingService, times(3)).generateEmbedding(anyString());
    }
}
