package com.freelancepilot.infrastructure.web.dto;

import com.freelancepilot.domain.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public final class AuthDtos {
    private AuthDtos() {}

    public record RegisterRequest(
            @Email @NotBlank String email,
            @NotBlank @Size(min = 8, max = 128) String password,
            @Size(max = 255) String fullName
    ) {}

    public record LoginRequest(
            @Email @NotBlank String email,
            @NotBlank String password
    ) {}

    public record AuthResponse(
            String token,
            long expiresInSeconds,
            UserSummary user
    ) {
        public static AuthResponse from(User user, String token, long expires) {
            return new AuthResponse(token, expires, UserSummary.from(user));
        }
    }

    public record UserSummary(UUID id, String email, String fullName) {
        public static UserSummary from(User u) {
            return new UserSummary(u.id(), u.email(), u.fullName());
        }
    }
}
