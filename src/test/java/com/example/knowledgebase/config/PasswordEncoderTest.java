package com.example.knowledgebase.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password4j.BcryptPassword4jPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

public class PasswordEncoderTest {
     private final PasswordEncoder passwordEncoder = new SecurityConfig().passwordEncoder();

    @Test
    void shouldEncodeAndVerifyPassword() {
        String rawPassword = "Welcome123";

        String encodedPassword = passwordEncoder.encode(rawPassword);

        assertNotEquals(rawPassword, encodedPassword);

        assertTrue(passwordEncoder.matches(rawPassword, encodedPassword));

        assertFalse(passwordEncoder.matches("WrongPassword", encodedPassword));
    }
}
