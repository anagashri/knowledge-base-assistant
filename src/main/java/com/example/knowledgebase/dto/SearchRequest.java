package com.example.knowledgebase.dto;

public record SearchRequest(
    String question,
    int topK ) {
}
