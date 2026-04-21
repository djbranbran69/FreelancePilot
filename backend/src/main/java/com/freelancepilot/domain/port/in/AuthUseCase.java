package com.freelancepilot.domain.port.in;

import com.freelancepilot.domain.model.User;

public interface AuthUseCase {
    AuthResult register(RegisterCommand command);
    AuthResult login(LoginCommand command);

    record RegisterCommand(String email, String password, String fullName) {}
    record LoginCommand(String email, String password) {}
    record AuthResult(User user, String token, long expiresInSeconds) {}
}
