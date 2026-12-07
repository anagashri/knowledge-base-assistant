package com.example.knowledgebase.dto;

import java.util.UUID;

public record LoginResult(
        UUID userId,
        UUID tenantId,
        String email,
        String role
) {}
