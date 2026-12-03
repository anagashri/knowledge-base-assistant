package com.example.knowledgebase.service;

import com.example.knowledgebase.dto.DocumentUploadResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DocumentIngestionService {

    private final TextChunkingService textChunkingService;
    private final EmbeddingService embeddingService;

    public DocumentIngestionService(
            TextChunkingService textChunkingService, EmbeddingService embeddingService) {
        this.textChunkingService = textChunkingService;
        this.embeddingService = embeddingService;
    }

    public List<EmbeddedChunk> processDocument(String extractedText) {
        List<String> chunks = textChunkingService.chunkText(extractedText);

        List<EmbeddedChunk> embeddedChunks = new ArrayList<>();

        for(int i = 0; i < chunks.size(); i++) {
            String chunk = chunks.get(i);
            float[] embedding = embeddingService.generateEmbedding(chunk);
            embeddedChunks.add(new EmbeddedChunk(i, chunk, embedding));
        }

        return embeddedChunks;
    }

    public record EmbeddedChunk(
            int chunkIndex,
            String content,
            float[] embedding
    ) {}
}
