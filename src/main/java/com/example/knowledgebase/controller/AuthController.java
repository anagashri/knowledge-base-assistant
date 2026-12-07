package com.example.knowledgebase.controller;

import com.example.knowledgebase.dto.*;
import com.example.knowledgebase.service.JwtService;
import com.example.knowledgebase.service.LoginService;
import com.example.knowledgebase.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final RegistrationService registrationService;
    private final LoginService loginService;
    private final JwtService jwtService;

    @Value("${app.jwt.expiration-seconds}")
    private long expirationSeconds;

    public AuthController(RegistrationService registrationService,
                          LoginService loginService,
                          JwtService jwtService, LoginService loginService1, JwtService jwtService1) {
        this.registrationService = registrationService;
        this.loginService = loginService1;
        this.jwtService = jwtService1;
    }

    @PostMapping("/register")
    public ResponseEntity<RegistrationResponse> register(
            @Valid @RequestBody RegistrationRequest request) {

        RegistrationResponse response = registrationService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        LoginResult loginResult = loginService.login(request);

        String token = jwtService.generateToken(loginResult);

        LoginResponse response = new LoginResponse(
                token,
                "Bearer",
                expirationSeconds
        );

        return ResponseEntity.ok(response);
    }
}
