package com.example.knowledgebase.service;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

@Service
public class EmbeddingService {
    private final EmbeddingModel embeddingModel;

    public EmbeddingService(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    @Retryable(
            includes = ResourceAccessException.class,
            maxRetriesString = "${app.retry.embedding.max-retries}",
            delayString = "${app.retry.embedding.initial-delay}",
            multiplierString = "${app.retry.embedding.multiplier}",
            maxDelayString = "${app.retry.embedding.max-delay}"
    )
    public float[] generateEmbedding(String text) {
        return embeddingModel.embed(text);
    }

    public void testEmbedding() {
        String text1 = "Employees can request reimbursement for approved business travel expenses.";
        String text2 = "How can I get money back for a work trip?";
        String text3 = "How do I reset my company password?";

        float[] vector1 = generateEmbedding(text1);
        float[] vector2 = generateEmbedding(text2);
        float[] vector3 = generateEmbedding(text3);

        System.out.println("Dimensions: " + vector1.length);

        System.out.println("Similarity between sentence 1 and 2: "
                + cosineSimilarity(vector1, vector2));

        System.out.println("Similarity between sentence 1 and 3: "
                + cosineSimilarity(vector1, vector3));
    }

    public double cosineSimilarity(float[] a, float[] b) {
        double dotProduct = 0.0;
        double magnitudeA = 0.0;
        double magnitudeB = 0.0;

        for (int i = 0; i < a.length; i++) {
            dotProduct += a[i] * b[i];
            magnitudeA += a[i] * a[i];
            magnitudeB += b[i] * b[i];
        }

        return dotProduct / (Math.sqrt(magnitudeA) * Math.sqrt(magnitudeB));
    }
}
