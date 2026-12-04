package com.example.knowledgebase.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class AskQuestionResponse {
    private String requestId;
    private String answer;
    private String status;
    private List<SourceReference> sources;

    public record SourceReference(
            String documentName,
            String excerpt
    ) {}
}
