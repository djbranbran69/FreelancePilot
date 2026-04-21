package com.freelancepilot.infrastructure.security;

import com.freelancepilot.domain.port.out.Clock;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

@Component
public class SystemClock implements Clock {

    private static final ZoneId PARIS = ZoneId.of("Europe/Paris");

    @Override
    public Instant now() {
        return Instant.now();
    }

    @Override
    public LocalDate today() {
        return LocalDate.now(PARIS);
    }
}
