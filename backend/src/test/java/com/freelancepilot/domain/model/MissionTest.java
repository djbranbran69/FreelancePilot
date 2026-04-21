package com.freelancepilot.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MissionTest {

    @Test
    void forecastedRevenue_isDailyRateTimesPlannedDays() {
        Mission m = mission(new BigDecimal("600"), new BigDecimal("10"), BigDecimal.ZERO, MissionStatus.DRAFT);
        assertThat(m.forecastedRevenue()).isEqualByComparingTo("6000.00");
    }

    @Test
    void realizedRevenue_isDailyRateTimesCompletedDays() {
        Mission m = mission(new BigDecimal("500"), new BigDecimal("10"), new BigDecimal("4.5"), MissionStatus.IN_PROGRESS);
        assertThat(m.realizedRevenue()).isEqualByComparingTo("2250.00");
    }

    @Test
    void cashed_onlyWhenPaid() {
        assertThat(mission(BigDecimal.TEN, BigDecimal.ONE, BigDecimal.ZERO, MissionStatus.PAID).isCashed()).isTrue();
        assertThat(mission(BigDecimal.TEN, BigDecimal.ONE, BigDecimal.ZERO, MissionStatus.INVOICED).isCashed()).isFalse();
    }

    @Test
    void contributesToForecast_excludesPaidAndCancelled() {
        assertThat(mission(BigDecimal.TEN, BigDecimal.ONE, BigDecimal.ZERO, MissionStatus.DRAFT).contributesToForecast()).isTrue();
        assertThat(mission(BigDecimal.TEN, BigDecimal.ONE, BigDecimal.ZERO, MissionStatus.IN_PROGRESS).contributesToForecast()).isTrue();
        assertThat(mission(BigDecimal.TEN, BigDecimal.ONE, BigDecimal.ZERO, MissionStatus.INVOICED).contributesToForecast()).isTrue();
        assertThat(mission(BigDecimal.TEN, BigDecimal.ONE, BigDecimal.ZERO, MissionStatus.PAID).contributesToForecast()).isFalse();
        assertThat(mission(BigDecimal.TEN, BigDecimal.ONE, BigDecimal.ZERO, MissionStatus.CANCELLED).contributesToForecast()).isFalse();
    }

    @Test
    void rejectsNegativeDailyRate() {
        assertThatThrownBy(() -> mission(new BigDecimal("-1"), BigDecimal.ONE, BigDecimal.ZERO, MissionStatus.DRAFT))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static Mission mission(BigDecimal rate, BigDecimal planned, BigDecimal completed, MissionStatus status) {
        Instant now = Instant.now();
        return new Mission(
                UUID.randomUUID(), UUID.randomUUID(),
                "ACME", rate, planned, completed, null, status, null, now, now);
    }
}
