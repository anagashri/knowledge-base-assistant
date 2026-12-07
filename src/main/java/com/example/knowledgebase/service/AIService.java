package com.example.knowledgebase.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AIService {
    private final ChatClient chatClient;
    private final VectorSearchService vectorSearchService;

    private static final String FALLBACK_ANSWER =
            "I couldn't find this information in the available documents.";

    @Value("${app.rag.top-k}")
    private int topK;

    public AIService(
            ChatClient.Builder chatClientBuilder,
            VectorSearchService vectorSearchService) {
        this.chatClient = chatClientBuilder.build();
        this.vectorSearchService = vectorSearchService;
    }

    public AnswerWithSources askQuestion(String question, UUID tenantId) {
        List<VectorSearchService.RetrievedChunk> retrievedChunks =
                vectorSearchService.searchSimilarChunks(question, topK, tenantId);

        if (retrievedChunks.isEmpty()) {
            return new AnswerWithSources(FALLBACK_ANSWER, List.of());
        }

        String context = retrievedChunks.stream()
                .map(VectorSearchService.RetrievedChunk::content)
                .collect(Collectors.joining("\n\n"));

        String answer = chatClient.prompt()
                .system("""
                    You are an enterprise knowledge-base assistant.

                    Your task is to answer the user's specific question
                    using only the supplied context.

                    Rules:
                    1. Identify the exact information requested.
                    2. Do not confuse related facts or numbers.
                    3. If the question asks for a duration, find the duration
                       associated with the specific activity mentioned.
                    4. Do not use unrelated information from the context.
                    5. If the answer is unavailable, say:
                       "I couldn't find this information in the available documents."
                    6. Keep answers concise and factual.
                    """)
                .user("""
                    Answer the question using ONLY the context provided below.
                    If the context does not contain the answer, clearly say:
                    "I couldn't find this information in the available documents."
                                            
                    Context: %s
                    Question: %s
                    """.formatted(context, question))
                .call()             // synchronous model call
                .content();         // executes the request and extracts the response as String

        if (answer != null && FALLBACK_ANSWER.equalsIgnoreCase(answer.trim())) {
            return new AnswerWithSources(answer, List.of());
        }

        return new AnswerWithSources(answer, retrievedChunks);
    }

    public record AnswerWithSources(
            String answer,
            List<VectorSearchService.RetrievedChunk> sources
    ) {}
}
