package com.example.knowledgebase.dto;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn
) {}
