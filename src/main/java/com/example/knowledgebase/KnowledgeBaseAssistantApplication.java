package com.example.knowledgebase;

import com.example.knowledgebase.service.EmbeddingService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class KnowledgeBaseAssistantApplication {
    @Bean
    CommandLineRunner testEmbedding(EmbeddingService embeddingService) {
        return args -> embeddingService.testEmbedding();
    }
    public static void main(String[] args) {
        SpringApplication.run(KnowledgeBaseAssistantApplication.class, args);
    }
}