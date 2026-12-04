package com.example.knowledgebase.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class Tenant {
    private UUID id;
    private String name;
    private Instant createdAt;
}
