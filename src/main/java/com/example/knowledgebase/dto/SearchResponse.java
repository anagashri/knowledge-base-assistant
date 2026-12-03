package com.example.knowledgebase.dto;

import java.util.UUID;

public record SearchResponse(
        UUID documentId,
        int chunkIndex,
        String content,
        double similarity
) {
}
