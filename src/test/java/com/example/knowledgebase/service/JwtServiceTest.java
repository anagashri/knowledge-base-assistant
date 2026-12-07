package com.example.knowledgebase.service;

import com.example.knowledgebase.config.JwtConfig;
import com.example.knowledgebase.dto.LoginResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class JwtServiceTest {
    private JwtService jwtService;
    private JwtDecoder jwtDecoder;

    private static final long EXPIRATION_SECONDS = 900;

    @BeforeEach
    void setUp() {

        String secret = java.util.Base64.getEncoder()
                .encodeToString(new byte[32]);

        JwtConfig jwtConfig = new JwtConfig();

        try {
            var field = JwtConfig.class.getDeclaredField("jwtSecret");
            field.setAccessible(true);
            field.set(jwtConfig, secret);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        var secretKey = jwtConfig.jwtSecretKey();

        JwtEncoder jwtEncoder = jwtConfig.jwtEncoder(secretKey);
        jwtDecoder = jwtConfig.jwtDecoder(secretKey);

        jwtService = new JwtService(jwtEncoder, EXPIRATION_SECONDS);
    }

    @Test
    void shouldGenerateValidJwtWithExpectedClaims() {

        UUID userId = UUID.randomUUID();
        UUID tenantId = UUID.randomUUID();

        LoginResult loginResult = new LoginResult(
                userId,
                tenantId,
                "employee@company.com",
                "USER"
        );

        String token = jwtService.generateToken(loginResult);

        assertNotNull(token);
        assertFalse(token.isBlank());

        Jwt decodedToken = jwtDecoder.decode(token);

        assertEquals(userId.toString(), decodedToken.getSubject());
        assertEquals(userId.toString(), decodedToken.getClaimAsString("userId"));
        assertEquals(tenantId.toString(), decodedToken.getClaimAsString("tenantId"));
        assertEquals("USER", decodedToken.getClaimAsString("role"));

        assertNotNull(decodedToken.getIssuedAt());
        assertNotNull(decodedToken.getExpiresAt());

        assertEquals(
                EXPIRATION_SECONDS,
                decodedToken.getExpiresAt().getEpochSecond()
                        - decodedToken.getIssuedAt().getEpochSecond()
        );
    }
}
