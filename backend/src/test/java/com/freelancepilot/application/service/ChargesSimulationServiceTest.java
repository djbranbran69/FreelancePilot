package com.freelancepilot.application.service;

import com.freelancepilot.domain.model.ActivityCategory;
import com.freelancepilot.domain.model.ChargesSimulation;
import com.freelancepilot.domain.model.LegalStatus;
import com.freelancepilot.domain.model.Profile;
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

class ChargesSimulationServiceTest {

    @Test
    void computesUrssafAndIncomeTaxFromCustomBase() {
        UUID userId = UUID.randomUUID();
        Instant now = Instant.now();
        Profile profile = new Profile(UUID.randomUUID(), userId,
                LegalStatus.MICRO_ENTREPRENEUR, ActivityCategory.BIC_SERVICES,
                new BigDecimal("500"),
                new BigDecimal("0.212"),
                new BigDecimal("0.022"),
                false, LocalDate.of(2024, 1, 1), now, now);

        ProfileRepository profiles = mock(ProfileRepository.class);
        MissionRepository missions = mock(MissionRepository.class);
        when(profiles.findByUserId(userId)).thenReturn(Optional.of(profile));
        when(missions.findAllByUserId(userId)).thenReturn(List.of());

        ChargesSimulation s = new ChargesSimulationService(profiles, missions)
                .simulate(userId, new BigDecimal("10000"));

        assertThat(s.urssafRate()).isEqualByComparingTo("0.212");
        assertThat(s.urssafAmount()).isEqualByComparingTo("2120.00");
        assertThat(s.incomeTaxAmount()).isEqualByComparingTo("220.00");
        assertThat(s.cfeProvision()).isEqualByComparingTo("300");
        assertThat(s.totalProvision()).isEqualByComparingTo("2640.00");
        assertThat(s.netAfterCharges()).isEqualByComparingTo("7360.00");
    }
}
