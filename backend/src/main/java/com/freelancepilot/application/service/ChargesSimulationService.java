package com.freelancepilot.application.service;

import com.freelancepilot.domain.exception.ProfileNotFoundException;
import com.freelancepilot.domain.model.ActivityCategory;
import com.freelancepilot.domain.model.ChargesSimulation;
import com.freelancepilot.domain.model.Mission;
import com.freelancepilot.domain.model.MissionStatus;
import com.freelancepilot.domain.model.Profile;
import com.freelancepilot.domain.port.in.ChargesSimulationUseCase;
import com.freelancepilot.domain.port.out.MissionRepository;
import com.freelancepilot.domain.port.out.ProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

@Service
public class ChargesSimulationService implements ChargesSimulationUseCase {

    private static final BigDecimal CFE_PROVISION = new BigDecimal("300");

    private final ProfileRepository profiles;
    private final MissionRepository missions;

    public ChargesSimulationService(ProfileRepository profiles, MissionRepository missions) {
        this.profiles = profiles;
        this.missions = missions;
    }

    @Override
    @Transactional(readOnly = true)
    public ChargesSimulation simulate(UUID userId, BigDecimal customRevenueBase) {
        Profile profile = profiles.findByUserId(userId)
                .orElseThrow(() -> new ProfileNotFoundException(userId));

        BigDecimal revenueBase = customRevenueBase != null
                ? customRevenueBase
                : cashedRevenueOf(userId);
        revenueBase = revenueBase.setScale(2, RoundingMode.HALF_UP);

        BigDecimal urssafRate = resolveUrssafRate(profile);
        BigDecimal urssafAmount = revenueBase.multiply(urssafRate)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal incomeTaxRate = profile.incomeTaxRate() != null
                ? profile.incomeTaxRate()
                : BigDecimal.ZERO;
        BigDecimal incomeTaxAmount = revenueBase.multiply(incomeTaxRate)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal total = urssafAmount.add(incomeTaxAmount).add(CFE_PROVISION)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal net = revenueBase.subtract(total).setScale(2, RoundingMode.HALF_UP);

        return new ChargesSimulation(
                revenueBase,
                urssafRate,
                urssafAmount,
                incomeTaxRate,
                incomeTaxAmount,
                CFE_PROVISION,
                total,
                net
        );
    }

    private BigDecimal cashedRevenueOf(UUID userId) {
        List<Mission> all = missions.findAllByUserId(userId);
        BigDecimal total = BigDecimal.ZERO;
        for (Mission m : all) {
            if (m.status() == MissionStatus.PAID) {
                total = total.add(m.realizedRevenue());
            }
        }
        return total;
    }

    /**
     * Taux URSSAF micro-entrepreneur 2024-2025 (hors versement libératoire).
     * Source : service-public.fr. Pris comme référence de simulation.
     */
    private BigDecimal resolveUrssafRate(Profile profile) {
        BigDecimal explicit = profile.chargesRate();
        if (explicit != null && explicit.signum() > 0) {
            return explicit;
        }
        ActivityCategory category = profile.activityCategory();
        return switch (category) {
            case BIC_VENTE -> new BigDecimal("0.123");
            case BIC_SERVICES -> new BigDecimal("0.212");
            case BNC_LIBERAL -> new BigDecimal("0.232");
        };
    }
}
