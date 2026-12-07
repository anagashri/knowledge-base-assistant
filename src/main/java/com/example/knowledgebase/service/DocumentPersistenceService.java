package com.example.knowledgebase.service;

import com.example.knowledgebase.dto.DocumentSummary;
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

    public List<DocumentSummary> findDocumentsByTenantId(UUID tenantId) {

        String sql = """
        SELECT
            d.id AS document_id,
            d.file_name,
            d.content_type,
            d.file_size,
            d.uploaded_at,
            COUNT(dc.id) AS chunk_count
        FROM documents d
        LEFT JOIN document_chunks dc ON d.id = dc.document_id
        WHERE d.tenant_id = ?
        GROUP BY d.id
        ORDER BY d.uploaded_at DESC
        """;

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> new DocumentSummary(
                        rs.getObject("document_id", UUID.class),
                        rs.getString("file_name"),
                        rs.getString("content_type"),
                        rs.getLong("file_size"),
                        rs.getTimestamp("uploaded_at").toInstant(),
                        rs.getInt("chunk_count")
                ),
                tenantId
        );
    }

    @Transactional
    public void saveDocument(
            UUID documentId,
            UUID tenantId,
            String fileName,
            String contentType,
            long fileSize,
            Instant uploadedAt,
            List<DocumentIngestionService.EmbeddedChunk> chunks) {

        String documentSql = """
                INSERT INTO documents (id, tenant_id, file_name, content_type, file_size, uploaded_at)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        OffsetDateTime uploadedAtDateTime = uploadedAt.atOffset(ZoneOffset.UTC);

        jdbcTemplate.update(
                documentSql,
                documentId,
                tenantId,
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

    public boolean deleteDocument(UUID documentId, UUID tenantId) {
        String sql = """
        DELETE FROM documents
        WHERE id = ?
          AND tenant_id = ?
        """;

        int rowsDeleted = jdbcTemplate.update(sql, documentId, tenantId);

        return rowsDeleted > 0;
    }
}
