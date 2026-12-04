package com.example.knowledgebase.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.resilience.annotation.EnableResilientMethods;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.web.client.ResourceAccessException;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@SpringJUnitConfig(classes = EmbeddingServiceRetryTest.TestConfig.class)
@TestPropertySource(properties = {
        "app.retry.embedding.max-retries=2",
        "app.retry.embedding.initial-delay=0ms",
        "app.retry.embedding.multiplier=2",
        "app.retry.embedding.max-delay=1ms"
})
public class EmbeddingServiceRetryTest {

    @Autowired
    private EmbeddingService embeddingService;

    @Autowired
    private EmbeddingModel embeddingModel;

    @BeforeEach
    void setUp() {
        reset(embeddingModel);
    }

    @Test
    void shouldRetryEmbeddingWhenTransientFailureOccurs() {
        float[] expectedEmbedding = {0.1f, 0.2f, 0.3f};

        when(embeddingModel.embed("employee leave policy"))
                .thenThrow(new ResourceAccessException("Connection failed"))
                .thenThrow(new ResourceAccessException("Connection timed out"))
                .thenReturn(expectedEmbedding);

        float[] actualEmbedding =
                embeddingService.generateEmbedding("employee leave policy");

        assertArrayEquals(expectedEmbedding, actualEmbedding);

        verify(embeddingModel, times(3))
                .embed("employee leave policy");
    }

    @Test
    void shouldNotRetryWhenPermanentFailureOccurs() {
        when(embeddingModel.embed("employee leave policy"))
                .thenThrow(new IllegalArgumentException("Invalid input"));

        assertThrows(
                IllegalArgumentException.class,
                () -> embeddingService.generateEmbedding("employee leave policy")
        );

        verify(embeddingModel, times(1))
                .embed("employee leave policy");
    }

    @Test
    void shouldPropagateExceptionAfterAllRetriesAreExhausted() {
        when(embeddingModel.embed("employee leave policy"))
                .thenThrow(new ResourceAccessException("Connection failed"));

        assertThrows(
                ResourceAccessException.class,
                () -> embeddingService.generateEmbedding("employee leave policy")
        );

        verify(embeddingModel, times(3))
                .embed("employee leave policy");
    }

    @Configuration
    @EnableResilientMethods
    @Import(EmbeddingService.class)
    static class TestConfig {

        @Bean
        EmbeddingModel embeddingModel() {
            return mock(EmbeddingModel.class);
        }
    }
}
