package com.freelancepilot.domain.port.in;

import com.freelancepilot.domain.model.Alert;

import java.util.List;
import java.util.UUID;

public interface AlertUseCase {
    List<Alert> generate(UUID userId);
}
