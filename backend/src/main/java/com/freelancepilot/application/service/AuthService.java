package com.freelancepilot.application.service;

import com.freelancepilot.domain.exception.EmailAlreadyUsedException;
import com.freelancepilot.domain.exception.InvalidCredentialsException;
import com.freelancepilot.domain.model.User;
import com.freelancepilot.domain.port.in.AuthUseCase;
import com.freelancepilot.domain.port.out.Clock;
import com.freelancepilot.domain.port.out.PasswordHasher;
import com.freelancepilot.domain.port.out.TokenProvider;
import com.freelancepilot.domain.port.out.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Service
public class AuthService implements AuthUseCase {

    private final UserRepository users;
    private final PasswordHasher hasher;
    private final TokenProvider tokens;
    private final Clock clock;

    public AuthService(UserRepository users,
                       PasswordHasher hasher,
                       TokenProvider tokens,
                       Clock clock) {
        this.users = users;
        this.hasher = hasher;
        this.tokens = tokens;
        this.clock = clock;
    }

    @Override
    @Transactional
    public AuthResult register(RegisterCommand command) {
        String email = normalize(command.email());
        if (users.existsByEmail(email)) {
            throw new EmailAlreadyUsedException(email);
        }
        Instant now = clock.now();
        User user = new User(
                UUID.randomUUID(),
                email,
                hasher.hash(command.password()),
                command.fullName(),
                now,
                now
        );
        User saved = users.save(user);
        TokenProvider.GeneratedToken token = tokens.generate(saved.id(), saved.email());
        return new AuthResult(saved, token.token(), token.expiresInSeconds());
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResult login(LoginCommand command) {
        String email = normalize(command.email());
        User user = users.findByEmail(email)
                .orElseThrow(InvalidCredentialsException::new);
        if (!hasher.matches(command.password(), user.passwordHash())) {
            throw new InvalidCredentialsException();
        }
        TokenProvider.GeneratedToken token = tokens.generate(user.id(), user.email());
        return new AuthResult(user, token.token(), token.expiresInSeconds());
    }

    private static String normalize(String email) {
        if (email == null) {
            return null;
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
