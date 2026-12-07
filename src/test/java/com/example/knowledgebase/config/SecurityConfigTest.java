package com.example.knowledgebase.config;

import com.example.knowledgebase.dto.LoginResult;
import com.example.knowledgebase.service.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = TestController.class,
        properties = {
                "app.jwt.secret=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=",
                "app.jwt.expiration-seconds=900"
        }
)
@Import({SecurityConfig.class, JwtConfig.class})
public class SecurityConfigTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtEncoder jwtEncoder;

    @Test
    void shouldRejectRequestWithoutToken() throws Exception {

        mockMvc.perform(get("/security-test/protected"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldAllowRequestWithValidToken() throws Exception {

        UUID userId = UUID.randomUUID();
        UUID tenantId = UUID.randomUUID();

        LoginResult loginResult = new LoginResult(
                userId,
                tenantId,
                "employee@company.com",
                "USER"
        );

        JwtService jwtService = new JwtService(jwtEncoder, 900);

        String token = jwtService.generateToken(loginResult);

        mockMvc.perform(
                        get("/security-test/protected")
                                .header(
                                        "Authorization",
                                        "Bearer " + token
                                )
                )
                .andExpect(status().isOk());
    }

    @Test
    void shouldRejectRequestWithInvalidToken() throws Exception {

        String invalidToken = "this.is.not.a.valid.jwt";
        mockMvc.perform(
                get("/security-test/protected")
                        .header(
                                "Authorization",
                                "Bearer " + invalidToken
                        )
        ).andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectRequestWithExpiredToken() throws Exception {

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(UUID.randomUUID().toString())
                .issuedAt(Instant.now().minusSeconds(120))
                .expiresAt(Instant.now().minusSeconds(60))
                .claim("userId", UUID.randomUUID().toString())
                .claim("tenantId", UUID.randomUUID().toString())
                .claim("role", "USER")
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        String expiredToken = jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)).getTokenValue();

        mockMvc.perform(
                get("/security-test/protected")
                        .header("Authorization", "Bearer " + expiredToken)
        ).andExpect(status().isUnauthorized());
    }
}
