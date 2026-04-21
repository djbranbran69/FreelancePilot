package com.freelancepilot.application.service;

import com.freelancepilot.domain.model.ActivityCategory;
import com.freelancepilot.domain.model.DashboardSnapshot;
import com.freelancepilot.domain.model.LegalStatus;
import com.freelancepilot.domain.model.Mission;
import com.freelancepilot.domain.model.MissionStatus;
import com.freelancepilot.domain.model.Profile;
import com.freelancepilot.domain.port.out.Clock;
import com.freelancepilot.domain.port.out.MissionRepository;
import com.freelancepilot.domain.port.out.ProfileRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DashboardServiceTest {

    @Test
    void computesCashedForecastedChargesAndNet() {
        UUID userId = UUID.randomUUID();
        Instant now = Instant.now();

        Profile profile = new Profile(
                UUID.randomUUID(), userId,
                LegalStatus.MICRO_ENTREPRENEUR, ActivityCategory.BIC_SERVICES,
                new BigDecimal("500"),
                new BigDecimal("0.22"),
                new BigDecimal("0.022"),
                false, LocalDate.of(2024, 1, 1), now, now);

        Mission paid = new Mission(UUID.randomUUID(), userId,
                "ACME", new BigDecimal("500"), new BigDecimal("10"), new BigDecimal("10"),
                LocalDate.now(), MissionStatus.PAID, null, now, now);
        Mission inProgress = new Mission(UUID.randomUUID(), userId,
                "Beta", new BigDecimal("600"), new BigDecimal("5"), new BigDecimal("2"),
                LocalDate.now(), MissionStatus.IN_PROGRESS, null, now, now);
        Mission cancelled = new Mission(UUID.randomUUID(), userId,
                "Gone", new BigDecimal("700"), new BigDecimal("10"), BigDecimal.ZERO,
                null, MissionStatus.CANCELLED, null, now, now);

        ProfileRepository profiles = mock(ProfileRepository.class);
        MissionRepository missions = mock(MissionRepository.class);
        Clock clock = mock(Clock.class);
        when(profiles.findByUserId(userId)).thenReturn(Optional.of(profile));
        when(missions.findAllByUserId(userId)).thenReturn(List.of(paid, inProgress, cancelled));
        when(clock.today()).thenReturn(LocalDate.of(2024, 6, 15));

        DashboardSnapshot snap = new DashboardService(profiles, missions, clock).snapshotFor(userId);

        assertThat(snap.cashedRevenue()).isEqualByComparingTo("5000.00"); // 500 * 10
        assertThat(snap.forecastedRevenue()).isEqualByComparingTo("3000.00"); // 600 * 5
        // charges = cashed * (0.22 + 0.022) = 5000 * 0.242 = 1210
        assertThat(snap.estimatedCharges()).isEqualByComparingTo("1210.00");
        assertThat(snap.netAvailable()).isEqualByComparingTo("3790.00");
        assertThat(snap.microCeiling()).isEqualByComparingTo("77700");
        assertThat(snap.ceilingUsageRatio()).isEqualByComparingTo("0.0644");
    }
}
