package com.freelancepilot.domain.port.out;

import java.util.UUID;

public interface TokenProvider {
    GeneratedToken generate(UUID userId, String email);
    UUID resolveUserId(String token);

    record GeneratedToken(String token, long expiresInSeconds) {}
}
