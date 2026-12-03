package com.example.knowledgebase.controller;

import com.example.knowledgebase.dto.DocumentUploadResponse;
import com.example.knowledgebase.service.DocumentIngestionService;
import com.example.knowledgebase.service.DocumentPersistenceService;
import com.example.knowledgebase.service.PdfExtractionService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final PdfExtractionService pdfExtractionService;
    private final DocumentIngestionService documentIngestionService;
    private final DocumentPersistenceService documentPersistenceService;

    public DocumentController(PdfExtractionService pdfExtractionService,
                              DocumentIngestionService documentIngestionService,
                              DocumentPersistenceService documentPersistenceService) {
        this.pdfExtractionService = pdfExtractionService;
        this.documentIngestionService = documentIngestionService;
        this.documentPersistenceService = documentPersistenceService;
    }

    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadDocument(
            @RequestParam("file") MultipartFile file) throws IOException {

        if(file.isEmpty()) {
            return ResponseEntity.badRequest().body("Uploaded file is empty");
        }

        if(!MediaType.APPLICATION_PDF_VALUE.equals(file.getContentType())) {
            return ResponseEntity.badRequest().body("Only PDF files are supported");
        }

        byte[] pdfData = file.getBytes();

        String extractedText = pdfExtractionService.extractText(pdfData);

        List<DocumentIngestionService.EmbeddedChunk> chunks =
                documentIngestionService.processDocument(extractedText);

        UUID documentId = UUID.randomUUID();
        Instant uploadedAt = Instant.now();

        documentPersistenceService.saveDocument(
                documentId,
                file.getOriginalFilename(),
                file.getContentType(),
                file.getSize(),
                uploadedAt,
                chunks);

        DocumentUploadResponse response = new DocumentUploadResponse(
                documentId,
                file.getOriginalFilename(),
                file.getContentType(),
                file.getSize(),
                Instant.now(),
                extractedText,
                chunks.size());

        return ResponseEntity.ok(response);
    }

}
