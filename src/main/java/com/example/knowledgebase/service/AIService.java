package com.example.knowledgebase.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AIService {
    private final ChatClient chatClient;

    public AIService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    public String askQuestion(String question) {
        return chatClient.prompt()
                .system("You are a helpful enterprise knowledge-base assistant. Answer clearly and concisely.")
                .user(question)
                .call()             // synchronous model call
                .content();         // executes the request and extracts the response as String
    }
}
