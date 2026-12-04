package com.example.knowledgebase.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class User {
    private UUID id;
    private UUID tenantId;
    private String email;
    private String passwordHash;
    private String role;
    private Instant createdAt;
}
