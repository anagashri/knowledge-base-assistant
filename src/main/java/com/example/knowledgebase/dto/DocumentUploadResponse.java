package com.example.knowledgebase.dto;

import java.time.Instant;
import java.util.UUID;

public record DocumentUploadResponse(
        UUID documentId,
        String fileName,
        String contentType,
        long fileSize,
        Instant uploadedAt,
        String extractedText,
        int chunkCount
) {
}
