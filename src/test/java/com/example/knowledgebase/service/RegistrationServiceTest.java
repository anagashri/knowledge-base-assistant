package com.example.knowledgebase.service;

import com.example.knowledgebase.dto.RegistrationRequest;
import com.example.knowledgebase.dto.RegistrationResponse;
import com.example.knowledgebase.exception.EmailAlreadyRegisteredException;
import com.example.knowledgebase.exception.TenantNotFoundException;
import com.example.knowledgebase.model.Tenant;
import com.example.knowledgebase.model.User;
import com.example.knowledgebase.repository.TenantRepository;
import com.example.knowledgebase.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class RegistrationServiceTest {
    private TenantRepository tenantRepository;
    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;

    private RegistrationService registrationService;

    private UUID tenantId;

    @BeforeEach
    void setUp() {
        tenantRepository = mock(TenantRepository.class);
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);

        registrationService = new RegistrationService(
                tenantRepository,
                userRepository,
                passwordEncoder
        );

        tenantId = UUID.randomUUID();
    }

    @Test
    void shouldRegisterUserSuccessfully() {
        RegistrationRequest request = new RegistrationRequest(
                tenantId,
                "user@company.com",
                "Welcome123"
        );

        when(tenantRepository.findById(tenantId))
                .thenReturn(Optional.of(
                        new Tenant(tenantId, "Engineering", Instant.now())
                ));

        when(userRepository.findByEmailAndTenantId(
                request.email(), tenantId))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode(request.password()))
                .thenReturn("hashed-password");

        RegistrationResponse response =
                registrationService.register(request);

        assertNotNull(response.userId());
        assertEquals(tenantId, response.tenantId());
        assertEquals("user@company.com", response.email());
        assertEquals("USER", response.role());

        verify(passwordEncoder).encode("Welcome123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldRejectRegistrationWhenTenantDoesNotExist() {
        RegistrationRequest request = new RegistrationRequest(
                tenantId,
                "user@company.com",
                "Welcome123"
        );

        when(tenantRepository.findById(tenantId))
                .thenReturn(Optional.empty());

        assertThrows(TenantNotFoundException.class,
                () -> registrationService.register(request));

        verifyNoInteractions(passwordEncoder);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldRejectRegistrationWhenEmailAlreadyExists() {
        RegistrationRequest request = new RegistrationRequest(
                tenantId,
                "user@company.com",
                "Welcome123"
        );

        User existingUser = new User(
                UUID.randomUUID(),
                tenantId,
                request.email(),
                "existing-hash",
                "USER",
                Instant.now()
        );

        when(tenantRepository.findById(tenantId))
                .thenReturn(Optional.of(
                        new Tenant(tenantId, "Engineering", Instant.now())
                ));

        when(userRepository.findByEmailAndTenantId(
                request.email(), tenantId))
                .thenReturn(Optional.of(existingUser));

        assertThrows(EmailAlreadyRegisteredException.class,
                () -> registrationService.register(request));

        verifyNoInteractions(passwordEncoder);
        verify(userRepository, never()).save(any(User.class));
    }
}
