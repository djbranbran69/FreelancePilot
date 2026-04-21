package com.freelancepilot.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProfileTest {

    @Test
    void ceiling_forServicesAndLiberal_is77700() {
        assertThat(profile(ActivityCategory.BIC_SERVICES).microCeiling())
                .isEqualByComparingTo("77700");
        assertThat(profile(ActivityCategory.BNC_LIBERAL).microCeiling())
                .isEqualByComparingTo("77700");
    }

    @Test
    void ceiling_forSales_is188700() {
        assertThat(profile(ActivityCategory.BIC_VENTE).microCeiling())
                .isEqualByComparingTo("188700");
    }

    @Test
    void chargesRate_mustBeWithin0And1() {
        assertThatThrownBy(() -> new Profile(
                UUID.randomUUID(), UUID.randomUUID(),
                LegalStatus.MICRO_ENTREPRENEUR, ActivityCategory.BIC_SERVICES,
                new BigDecimal("500"), new BigDecimal("1.5"), BigDecimal.ZERO, false,
                LocalDate.now(), Instant.now(), Instant.now()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static Profile profile(ActivityCategory category) {
        Instant now = Instant.now();
        return new Profile(UUID.randomUUID(), UUID.randomUUID(),
                LegalStatus.MICRO_ENTREPRENEUR, category,
                new BigDecimal("500"), new BigDecimal("0.22"), BigDecimal.ZERO, false,
                LocalDate.of(2024, 1, 1), now, now);
    }
}
