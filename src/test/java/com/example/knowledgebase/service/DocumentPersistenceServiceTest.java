package com.example.knowledgebase.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class DocumentPersistenceServiceTest {
    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private DocumentPersistenceService documentPersistenceService;

    @Test
    void shouldDeleteDocumentWhenItBelongsToTenant() {
        UUID documentId = UUID.randomUUID();
        UUID tenantId = UUID.randomUUID();

        when(jdbcTemplate.update(
                anyString(), eq(documentId), eq(tenantId)
        )).thenReturn(1);

        boolean deleted =
                documentPersistenceService.deleteDocument(documentId, tenantId);

        assertTrue(deleted);
    }

    @Test
    void shouldNotDeleteDocumentWhenItBelongsToAnotherTenant() {
        UUID documentId = UUID.randomUUID();
        UUID tenantId = UUID.randomUUID();

        when(jdbcTemplate.update(
                anyString(), eq(documentId), eq(tenantId)
        )).thenReturn(0);

        boolean deleted =
                documentPersistenceService.deleteDocument(documentId, tenantId);

        assertFalse(deleted);
    }

    @Test
    void shouldReturnFalseWhenDocumentDoesNotExist() {
        UUID documentId = UUID.randomUUID();
        UUID tenantId = UUID.randomUUID();

        when(jdbcTemplate.update(
                anyString(), eq(documentId), eq(tenantId)
        )).thenReturn(0);

        boolean deleted =
                documentPersistenceService.deleteDocument(documentId, tenantId);

        assertFalse(deleted);
    }
}
