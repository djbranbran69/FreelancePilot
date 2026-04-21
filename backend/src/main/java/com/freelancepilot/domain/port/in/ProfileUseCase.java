package com.freelancepilot.domain.port.in;

import com.freelancepilot.domain.model.ActivityCategory;
import com.freelancepilot.domain.model.LegalStatus;
import com.freelancepilot.domain.model.Profile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public interface ProfileUseCase {
    Profile upsertProfile(UUID userId, UpsertProfileCommand command);
    Profile getProfile(UUID userId);

    record UpsertProfileCommand(
            LegalStatus legalStatus,
            ActivityCategory activityCategory,
            BigDecimal defaultDailyRate,
            BigDecimal chargesRate,
            BigDecimal incomeTaxRate,
            boolean vatLiable,
            LocalDate activityStartDate
    ) {}
}
