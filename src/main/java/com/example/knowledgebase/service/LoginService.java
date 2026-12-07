package com.example.knowledgebase.service;

import com.example.knowledgebase.dto.LoginRequest;
import com.example.knowledgebase.dto.LoginResult;
import com.example.knowledgebase.exception.InvalidCredentialsException;
import com.example.knowledgebase.model.User;
import com.example.knowledgebase.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class LoginService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public LoginService(UserRepository userRepository,
                        PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public LoginResult login(LoginRequest request) {
        User user = userRepository.findByEmailAndTenantId(
                request.email(),
                request.tenantId()
        ).orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if(!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        return new LoginResult(
                user.getId(),
                user.getTenantId(),
                user.getEmail(),
                user.getRole()
        );
    }
}
