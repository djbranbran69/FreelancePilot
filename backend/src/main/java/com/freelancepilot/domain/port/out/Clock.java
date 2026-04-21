package com.freelancepilot.domain.port.out;

import java.time.Instant;
import java.time.LocalDate;

public interface Clock {
    Instant now();
    LocalDate today();
}
