package com.freelancepilot.application.service;

import com.freelancepilot.domain.exception.ProfileNotFoundException;
import com.freelancepilot.domain.model.Profile;
import com.freelancepilot.domain.port.in.ProfileUseCase;
import com.freelancepilot.domain.port.out.Clock;
import com.freelancepilot.domain.port.out.ProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Service
public class ProfileService implements ProfileUseCase {

    private final ProfileRepository profiles;
    private final Clock clock;

    public ProfileService(ProfileRepository profiles, Clock clock) {
        this.profiles = profiles;
        this.clock = clock;
    }

    @Override
    @Transactional
    public Profile upsertProfile(UUID userId, UpsertProfileCommand command) {
        Instant now = clock.now();
        Profile existing = profiles.findByUserId(userId).orElse(null);
        Profile toSave = new Profile(
                existing != null ? existing.id() : UUID.randomUUID(),
                userId,
                command.legalStatus(),
                command.activityCategory(),
                command.defaultDailyRate(),
                command.chargesRate(),
                command.incomeTaxRate() != null ? command.incomeTaxRate() : BigDecimal.ZERO,
                command.vatLiable(),
                command.activityStartDate(),
                existing != null ? existing.createdAt() : now,
                now
        );
        return profiles.save(toSave);
    }

    @Override
    @Transactional(readOnly = true)
    public Profile getProfile(UUID userId) {
        return profiles.findByUserId(userId)
                .orElseThrow(() -> new ProfileNotFoundException(userId));
    }
}
