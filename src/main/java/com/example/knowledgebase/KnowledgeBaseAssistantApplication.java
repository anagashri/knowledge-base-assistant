package com.example.knowledgebase;

import com.example.knowledgebase.service.EmbeddingService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class KnowledgeBaseAssistantApplication {
    public static void main(String[] args) {
        SpringApplication.run(KnowledgeBaseAssistantApplication.class, args);
    }
}