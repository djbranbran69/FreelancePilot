package com.freelancepilot.application.service;

import com.freelancepilot.domain.exception.EmailAlreadyUsedException;
import com.freelancepilot.domain.exception.InvalidCredentialsException;
import com.freelancepilot.domain.model.User;
import com.freelancepilot.domain.port.in.AuthUseCase;
import com.freelancepilot.domain.port.out.Clock;
import com.freelancepilot.domain.port.out.PasswordHasher;
import com.freelancepilot.domain.port.out.TokenProvider;
import com.freelancepilot.domain.port.out.UserRepository;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    @Test
    void register_createsUserAndReturnsToken() {
        UserRepository users = mock(UserRepository.class);
        PasswordHasher hasher = mock(PasswordHasher.class);
        TokenProvider tokens = mock(TokenProvider.class);
        Clock clock = mock(Clock.class);

        when(users.existsByEmail("alice@example.com")).thenReturn(false);
        when(hasher.hash("password123")).thenReturn("HASHED");
        when(users.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(tokens.generate(any(UUID.class), anyString()))
                .thenReturn(new TokenProvider.GeneratedToken("jwt", 3600));
        when(clock.now()).thenReturn(Instant.parse("2024-01-01T00:00:00Z"));

        AuthUseCase.AuthResult res = new AuthService(users, hasher, tokens, clock)
                .register(new AuthUseCase.RegisterCommand("Alice@Example.com ", "password123", "Alice"));

        assertThat(res.token()).isEqualTo("jwt");
        assertThat(res.user().email()).isEqualTo("alice@example.com");
        assertThat(res.user().passwordHash()).isEqualTo("HASHED");
    }

    @Test
    void register_rejectsExistingEmail() {
        UserRepository users = mock(UserRepository.class);
        when(users.existsByEmail("bob@example.com")).thenReturn(true);
        AuthService svc = new AuthService(users, mock(PasswordHasher.class), mock(TokenProvider.class), mock(Clock.class));

        assertThatThrownBy(() -> svc.register(new AuthUseCase.RegisterCommand("bob@example.com", "password123", null)))
                .isInstanceOf(EmailAlreadyUsedException.class);
    }

    @Test
    void login_rejectsBadPassword() {
        UserRepository users = mock(UserRepository.class);
        PasswordHasher hasher = mock(PasswordHasher.class);
        User existing = new User(UUID.randomUUID(), "bob@example.com", "HASHED", null,
                Instant.now(), Instant.now());
        when(users.findByEmail("bob@example.com")).thenReturn(Optional.of(existing));
        when(hasher.matches("bad", "HASHED")).thenReturn(false);

        AuthService svc = new AuthService(users, hasher, mock(TokenProvider.class), mock(Clock.class));
        assertThatThrownBy(() -> svc.login(new AuthUseCase.LoginCommand("bob@example.com", "bad")))
                .isInstanceOf(InvalidCredentialsException.class);
    }
}
