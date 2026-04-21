package com.freelancepilot.domain.port.in;

import com.freelancepilot.domain.model.DashboardSnapshot;

import java.util.UUID;

public interface DashboardUseCase {
    DashboardSnapshot snapshotFor(UUID userId);
}
