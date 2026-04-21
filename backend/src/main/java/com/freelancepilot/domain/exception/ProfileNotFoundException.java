package com.freelancepilot.domain.exception;

import java.util.UUID;

public class ProfileNotFoundException extends DomainException {
    public ProfileNotFoundException(UUID userId) {
        super("Profile not found for user: " + userId);
    }
}
