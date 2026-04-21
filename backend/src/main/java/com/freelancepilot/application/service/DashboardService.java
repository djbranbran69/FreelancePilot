package com.freelancepilot.application.service;

import com.freelancepilot.domain.exception.ProfileNotFoundException;
import com.freelancepilot.domain.model.DashboardSnapshot;
import com.freelancepilot.domain.model.Mission;
import com.freelancepilot.domain.model.MissionStatus;
import com.freelancepilot.domain.model.Profile;
import com.freelancepilot.domain.port.in.DashboardUseCase;
import com.freelancepilot.domain.port.out.Clock;
import com.freelancepilot.domain.port.out.MissionRepository;
import com.freelancepilot.domain.port.out.ProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Month;
import java.util.List;
import java.util.UUID;

@Service
public class DashboardService implements DashboardUseCase {

    private final ProfileRepository profiles;
    private final MissionRepository missions;
    private final Clock clock;

    public DashboardService(ProfileRepository profiles,
                            MissionRepository missions,
                            Clock clock) {
        this.profiles = profiles;
        this.missions = missions;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardSnapshot snapshotFor(UUID userId) {
        Profile profile = profiles.findByUserId(userId)
                .orElseThrow(() -> new ProfileNotFoundException(userId));

        LocalDate today = clock.today();
        LocalDate yearStart = today.withMonth(Month.JANUARY.getValue()).withDayOfMonth(1);
        LocalDate yearEnd = today.withMonth(Month.DECEMBER.getValue()).withDayOfMonth(31);

        List<Mission> all = missions.findAllByUserId(userId);

        BigDecimal cashed = BigDecimal.ZERO;
        BigDecimal forecasted = BigDecimal.ZERO;
        for (Mission m : all) {
            if (m.status() == MissionStatus.CANCELLED) {
                continue;
            }
            if (m.isCashed()) {
                cashed = cashed.add(m.realizedRevenue());
            } else if (m.contributesToForecast()) {
                // prévisionnel : jours facturés déjà engagés + reste prévu
                BigDecimal base = m.status() == MissionStatus.IN_PROGRESS
                        ? m.forecastedRevenue()
                        : m.status() == MissionStatus.INVOICED
                            ? m.realizedRevenue().max(m.forecastedRevenue())
                            : m.forecastedRevenue();
                forecasted = forecasted.add(base);
            }
        }
        cashed = cashed.setScale(2, RoundingMode.HALF_UP);
        forecasted = forecasted.setScale(2, RoundingMode.HALF_UP);

        BigDecimal chargesRate = profile.chargesRate().add(profile.incomeTaxRate());
        BigDecimal estimatedCharges = cashed
                .multiply(chargesRate)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal net = cashed.subtract(estimatedCharges).setScale(2, RoundingMode.HALF_UP);

        BigDecimal ceiling = profile.microCeiling();
        BigDecimal ratio = ceiling.signum() == 0
                ? BigDecimal.ZERO
                : cashed.divide(ceiling, 4, RoundingMode.HALF_UP);

        return new DashboardSnapshot(
                yearStart,
                yearEnd,
                cashed,
                forecasted,
                estimatedCharges,
                net,
                cashed,
                ceiling,
                ratio
        );
    }
}
