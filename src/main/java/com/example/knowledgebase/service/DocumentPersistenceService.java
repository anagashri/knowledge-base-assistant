package com.example.knowledgebase.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class DocumentPersistenceService {
    private final JdbcTemplate jdbcTemplate;

    public DocumentPersistenceService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public void saveDocument(
            UUID documentId,
            String fileName,
            String contentType,
            long fileSize,
            Instant uploadedAt,
            List<DocumentIngestionService.EmbeddedChunk> chunks) {

        String documentSql = """
                INSERT INTO documents (id, file_name, content_type, file_size, uploaded_at)
                VALUES (?, ?, ?, ?, ?)
                """;

        OffsetDateTime uploadedAtDateTime = uploadedAt.atOffset(ZoneOffset.UTC);

        jdbcTemplate.update(
                documentSql,
                documentId,
                fileName,
                contentType,
                fileSize,
                uploadedAtDateTime
        );

        String chunkSql = """
                INSERT INTO document_chunks
                (document_id, chunk_index, content, embedding)
                VALUES (?, ?, ?, ?::vector)
                """;

        jdbcTemplate.batchUpdate(
                chunkSql,
                chunks,
                chunks.size(),
                (ps, chunk) -> {
                    ps.setObject(1, documentId);
                    ps.setInt(2, chunk.chunkIndex());
                    ps.setString(3, chunk.content());
                    ps.setString(4, Arrays.toString(chunk.embedding()));
                }
        );
    }
}
