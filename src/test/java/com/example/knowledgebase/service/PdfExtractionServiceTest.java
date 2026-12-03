package com.example.knowledgebase.service;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class PdfExtractionServiceTest {

    private final PdfExtractionService pdfExtractionService = new PdfExtractionService();

    @Test
    void shouldExtractTextFromPdf() throws IOException {

        byte[] pdfData = Files.readAllBytes(Path.of("src/test/resources/sample.pdf"));

        String extractedText = pdfExtractionService.extractText(pdfData);

        assertNotNull(extractedText);
        assertFalse(extractedText.isBlank());

        System.out.println(extractedText);
    }
}
