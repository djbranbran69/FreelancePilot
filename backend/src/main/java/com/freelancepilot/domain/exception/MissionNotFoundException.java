package com.freelancepilot.domain.exception;

import java.util.UUID;

public class MissionNotFoundException extends DomainException {
    public MissionNotFoundException(UUID id) {
        super("Mission not found: " + id);
    }
}
