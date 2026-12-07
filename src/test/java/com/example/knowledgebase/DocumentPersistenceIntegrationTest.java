//package com.example.knowledgebase;
//
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.test.context.DynamicPropertyRegistry;
//import org.springframework.test.context.DynamicPropertySource;
//import org.testcontainers.containers.PostgreSQLContainer;
//import org.testcontainers.junit.jupiter.Container;
//import org.testcontainers.junit.jupiter.Testcontainers;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//
//@Testcontainers
//@SpringBootTest(properties = {
//        "spring.sql.init.mode=always"
//})
//public class DocumentPersistenceIntegrationTest {
//    @Autowired
//    private JdbcTemplate jdbcTemplate;
//
//    @Container
//    static PostgreSQLContainer<?> postgres =
//            new PostgreSQLContainer<>("pgvector/pgvector:pg17")
//                    .withDatabaseName("knowledgebase_test")
//                    .withUsername("test")
//                    .withPassword("test");
//
//    @DynamicPropertySource
//    static void configureProperties(DynamicPropertyRegistry registry) {
//        registry.add("spring.datasource.url", postgres::getJdbcUrl);
//        registry.add("spring.datasource.username", postgres::getUsername);
//        registry.add("spring.datasource.password", postgres::getPassword);
//    }
//
//    @Test
//    void shouldInitializeDatabaseSchema() {
//        Integer count = jdbcTemplate.queryForObject(
//                """
//                SELECT COUNT(*)
//                FROM information_schema.tables
//                WHERE table_schema = 'public'
//                  AND table_name IN (
//                      'tenants',
//                      'users',
//                      'documents',
//                      'document_chunks'
//                  )
//                """,
//                Integer.class
//        );
//
//        assertEquals(4, count);
//    }
//}
