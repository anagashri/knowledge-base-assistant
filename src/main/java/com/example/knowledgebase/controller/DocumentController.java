package com.example.knowledgebase.controller;

import com.example.knowledgebase.dto.DocumentSummary;
import com.example.knowledgebase.dto.DocumentUploadResponse;
import com.example.knowledgebase.dto.SearchRequest;
import com.example.knowledgebase.dto.SearchResponse;
import com.example.knowledgebase.service.DocumentIngestionService;
import com.example.knowledgebase.service.DocumentPersistenceService;
import com.example.knowledgebase.service.PdfExtractionService;
import com.example.knowledgebase.service.VectorSearchService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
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
    private final VectorSearchService vectorSearchService;

    public DocumentController(PdfExtractionService pdfExtractionService,
                              DocumentIngestionService documentIngestionService,
                              DocumentPersistenceService documentPersistenceService,
                              VectorSearchService vectorSearchService) {
        this.pdfExtractionService = pdfExtractionService;
        this.documentIngestionService = documentIngestionService;
        this.documentPersistenceService = documentPersistenceService;
        this.vectorSearchService = vectorSearchService;
    }

    @GetMapping
    public ResponseEntity<List<DocumentSummary>> listDocuments(
            @AuthenticationPrincipal Jwt jwt) {

        UUID tenantId = UUID.fromString(jwt.getClaimAsString("tenantId"));

        List<DocumentSummary> documents =
                documentPersistenceService.findDocumentsByTenantId(tenantId);

        return ResponseEntity.ok(documents);
    }

    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal Jwt jwt) throws IOException {

        if(file.isEmpty()) {
            return ResponseEntity.badRequest().body("Uploaded file is empty");
        }

        if(!MediaType.APPLICATION_PDF_VALUE.equals(file.getContentType())) {
            return ResponseEntity.badRequest().body("Only PDF files are supported");
        }

        UUID tenantId = UUID.fromString(jwt.getClaimAsString("tenantId"));

        byte[] pdfData = file.getBytes();

        String extractedText = pdfExtractionService.extractText(pdfData);

        List<DocumentIngestionService.EmbeddedChunk> chunks =
                documentIngestionService.processDocument(extractedText);

        UUID documentId = UUID.randomUUID();
        Instant uploadedAt = Instant.now();

        documentPersistenceService.saveDocument(
                documentId,
                tenantId,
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
                chunks.size());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/search")
    public ResponseEntity<List<SearchResponse>> search(
            @RequestBody SearchRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        UUID tenantId = UUID.fromString(jwt.getClaimAsString("tenantId"));

        List<VectorSearchService.RetrievedChunk> results = vectorSearchService.searchSimilarChunks(
                request.question(), request.topK(), tenantId);

        List<SearchResponse> response = results.stream()
                .map(chunk -> new SearchResponse(
                        chunk.documentId(),
                        chunk.chunkIndex(),
                        chunk.content(),
                        chunk.similarity()))
                .toList();

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{documentId}")
    public ResponseEntity<Void> deleteDocument(
            @PathVariable UUID documentId,
            @AuthenticationPrincipal Jwt jwt) {

        UUID tenantId = UUID.fromString(jwt.getClaimAsString("tenantId"));

        boolean deleted =
                documentPersistenceService.deleteDocument(documentId, tenantId);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}
