package com.freelancepilot.infrastructure.web.dto;

import com.freelancepilot.domain.model.ActivityCategory;
import com.freelancepilot.domain.model.LegalStatus;
import com.freelancepilot.domain.model.Profile;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public final class ProfileDtos {
    private ProfileDtos() {}

    public record UpsertProfileRequest(
            @NotNull LegalStatus legalStatus,
            @NotNull ActivityCategory activityCategory,
            @NotNull @DecimalMin("0.0") BigDecimal defaultDailyRate,
            @NotNull @DecimalMin("0.0") @DecimalMax("1.0") BigDecimal chargesRate,
            @DecimalMin("0.0") @DecimalMax("1.0") BigDecimal incomeTaxRate,
            boolean vatLiable,
            @NotNull LocalDate activityStartDate
    ) {}

    public record ProfileResponse(
            UUID id,
            UUID userId,
            LegalStatus legalStatus,
            ActivityCategory activityCategory,
            BigDecimal defaultDailyRate,
            BigDecimal chargesRate,
            BigDecimal incomeTaxRate,
            boolean vatLiable,
            LocalDate activityStartDate,
            BigDecimal microCeiling
    ) {
        public static ProfileResponse from(Profile p) {
            return new ProfileResponse(
                    p.id(),
                    p.userId(),
                    p.legalStatus(),
                    p.activityCategory(),
                    p.defaultDailyRate(),
                    p.chargesRate(),
                    p.incomeTaxRate(),
                    p.vatLiable(),
                    p.activityStartDate(),
                    p.microCeiling()
            );
        }
    }
}
