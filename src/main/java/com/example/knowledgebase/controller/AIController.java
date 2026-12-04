package com.example.knowledgebase.controller;

import com.example.knowledgebase.dto.AskQuestionRequest;
import com.example.knowledgebase.dto.AskQuestionResponse;
import jakarta.validation.Valid;
import com.example.knowledgebase.service.AIService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/ai")
public class AIController {
    private final AIService aiService;

    public AIController(AIService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/ask")
    public ResponseEntity<AskQuestionResponse> askQuestion(
            @Valid @RequestBody AskQuestionRequest request) {

        AIService.AnswerWithSources result =
                aiService.askQuestion(request.getQuestion());

        AskQuestionResponse response = new AskQuestionResponse();
        response.setRequestId(UUID.randomUUID().toString());
        response.setAnswer(result.answer());
        response.setSources(result.sources().stream()
                .map(chunk -> new AskQuestionResponse.SourceReference(
                        chunk.documentName(),
                        chunk.content()
                ))
                .toList());
        response.setStatus("SUCCESS");

        return ResponseEntity.ok(response);
    }
}
