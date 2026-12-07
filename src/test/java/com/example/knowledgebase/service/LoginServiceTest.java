package com.example.knowledgebase.service;

import com.example.knowledgebase.dto.LoginRequest;
import com.example.knowledgebase.dto.LoginResult;
import com.example.knowledgebase.exception.InvalidCredentialsException;
import com.example.knowledgebase.model.User;
import com.example.knowledgebase.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LoginServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private LoginService loginService;

    @Test
    void shouldLoginSuccessfully() {

        UUID tenantId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        LoginRequest request = new LoginRequest(
                tenantId,
                "employee@company.com",
                "password123"
        );

        User user = createUser(userId, tenantId);

        when(userRepository.findByEmailAndTenantId(
                request.email(), tenantId)).thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                request.password(), user.getPasswordHash())).thenReturn(true);

        LoginResult result = loginService.login(request);

        assertNotNull(result);
        assertEquals(userId, result.userId());
        assertEquals(tenantId, result.tenantId());
        assertEquals("employee@company.com", result.email());
        assertEquals("USER", result.role());

        verify(passwordEncoder).matches(
                request.password(), user.getPasswordHash());
    }

    @Test
    void shouldThrowExceptionWhenPasswordIsIncorrect() {

        UUID tenantId = UUID.randomUUID();

        LoginRequest request = new LoginRequest(
                tenantId,
                "employee@company.com",
                "wrongPassword"
        );

        User user = createUser(UUID.randomUUID(), tenantId);

        when(userRepository.findByEmailAndTenantId(
                request.email(), tenantId)).thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                request.password(), user.getPasswordHash())).thenReturn(false);

        assertThrows(
                InvalidCredentialsException.class,
                () -> loginService.login(request)
        );
    }

    @Test
    void shouldThrowExceptionWhenUserDoesNotExist() {

        UUID tenantId = UUID.randomUUID();

        LoginRequest request = new LoginRequest(
                tenantId,
                "unknown@company.com",
                "password123"
        );

        when(userRepository.findByEmailAndTenantId(
                request.email(), tenantId
        )).thenReturn(Optional.empty());

        assertThrows(
                InvalidCredentialsException.class,
                () -> loginService.login(request)
        );

        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }

    @Test
    void shouldLookupUserUsingProvidedTenantId() {

        UUID tenantId = UUID.randomUUID();

        LoginRequest request = new LoginRequest(
                tenantId,
                "employee@company.com",
                "password123"
        );

        when(userRepository.findByEmailAndTenantId(
                request.email(), tenantId
        )).thenReturn(Optional.empty());

        assertThrows(
                InvalidCredentialsException.class,
                () -> loginService.login(request)
        );

        verify(userRepository).findByEmailAndTenantId(
                request.email(), tenantId
        );
    }

    private User createUser(UUID userId, UUID tenantId) {
        User user = new User();

        user.setId(userId);
        user.setTenantId(tenantId);
        user.setEmail("employee@company.com");
        user.setPasswordHash("encodedPassword");
        user.setRole("USER");

        return user;
    }
}
