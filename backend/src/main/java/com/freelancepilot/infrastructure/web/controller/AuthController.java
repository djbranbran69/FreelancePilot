package com.freelancepilot.infrastructure.web.controller;

import com.freelancepilot.domain.port.in.AuthUseCase;
import com.freelancepilot.infrastructure.web.dto.AuthDtos;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthUseCase auth;

    public AuthController(AuthUseCase auth) {
        this.auth = auth;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthDtos.AuthResponse> register(@Valid @RequestBody AuthDtos.RegisterRequest body) {
        AuthUseCase.AuthResult r = auth.register(
                new AuthUseCase.RegisterCommand(body.email(), body.password(), body.fullName()));
        return ResponseEntity.ok(AuthDtos.AuthResponse.from(r.user(), r.token(), r.expiresInSeconds()));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthDtos.AuthResponse> login(@Valid @RequestBody AuthDtos.LoginRequest body) {
        AuthUseCase.AuthResult r = auth.login(new AuthUseCase.LoginCommand(body.email(), body.password()));
        return ResponseEntity.ok(AuthDtos.AuthResponse.from(r.user(), r.token(), r.expiresInSeconds()));
    }
}
