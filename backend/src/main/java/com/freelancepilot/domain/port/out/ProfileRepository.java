package com.freelancepilot.domain.port.out;

import com.freelancepilot.domain.model.Profile;

import java.util.Optional;
import java.util.UUID;

public interface ProfileRepository {
    Profile save(Profile profile);
    Optional<Profile> findByUserId(UUID userId);
}
