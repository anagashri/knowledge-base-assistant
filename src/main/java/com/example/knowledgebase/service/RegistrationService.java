package com.example.knowledgebase.service;

import com.example.knowledgebase.dto.RegistrationRequest;
import com.example.knowledgebase.dto.RegistrationResponse;
import com.example.knowledgebase.exception.EmailAlreadyRegisteredException;
import com.example.knowledgebase.exception.TenantNotFoundException;
import com.example.knowledgebase.model.User;
import com.example.knowledgebase.repository.TenantRepository;
import com.example.knowledgebase.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class RegistrationService {
    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(
            TenantRepository tenantRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.tenantRepository = tenantRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public RegistrationResponse register(RegistrationRequest request) {
        // Verify tenant exists
        tenantRepository.findById(request.tenantId())
                .orElseThrow(() -> new TenantNotFoundException("Tenant not found"));

        // Check whether the email is already registered
        userRepository.findByEmailAndTenantId(
                request.email(), request.tenantId()
        ).ifPresent(user -> {
            throw new EmailAlreadyRegisteredException("Email is already registered for this tenant");
        });

        // Hash the password
        String passwordHash = passwordEncoder.encode(request.password());

        // Create the user
        User user = new User(
                UUID.randomUUID(),
                request.tenantId(),
                request.email(),
                passwordHash,
                "USER",
                Instant.now()
        );

        // Persist the user
        userRepository.save(user);

        // Return safe response data
        return new RegistrationResponse(
                user.getId(),
                user.getTenantId(),
                user.getEmail(),
                user.getRole()
        );
    }
}
