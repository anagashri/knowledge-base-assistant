package com.example.knowledgebase.service;

import com.example.knowledgebase.dto.LoginResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class JwtService {
    private final JwtEncoder jwtEncoder;
    private final long expirationSeconds;

    public JwtService(
            JwtEncoder jwtEncoder,
            @Value("${app.jwt.expiration-seconds}") long expirationSeconds) {
        this.jwtEncoder = jwtEncoder;
        this.expirationSeconds = expirationSeconds;
    }

    public String generateToken(LoginResult loginResult) {
        Instant now = Instant.now();  // To avoid timezone related inconsistencies, JWT timestamps are UTC
        Instant expiresAt = now.plusSeconds(expirationSeconds);  // 15 minutes

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(loginResult.userId().toString())
                .issuedAt(now)
                .expiresAt(expiresAt)
                .claim("userId", loginResult.userId().toString())
                .claim("tenantId", loginResult.tenantId().toString())
                .claim("role", loginResult.role())
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256)
                .type("JWT")
                .build();

        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).
                getTokenValue();
    }

}
