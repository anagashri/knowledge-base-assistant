package org.example.knowledgebase.controller;

import jakarta.validation.Valid;
import org.example.knowledgebase.dto.AskQuestionRequest;
import org.example.knowledgebase.dto.AskQuestionResponse;
import org.example.knowledgebase.service.AIService;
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
        String answer = aiService.askQuestion(request.getQuestion());

        AskQuestionResponse response = new AskQuestionResponse();
        response.setRequestId(UUID.randomUUID().toString());
        response.setAnswer(answer);
        response.setStatus("SUCCESS");

        return ResponseEntity.ok(response);
    }
}
