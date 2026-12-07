package com.example.knowledgebase.dto;

import java.time.Instant;
import java.util.UUID;

public record DocumentSummary(
        UUID documentId,
        String fileName,
        String contentType,
        long fileSize,
        Instant uploadedAt,
        int chunkCount
) {}
