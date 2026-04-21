package com.freelancepilot.application.service;

import com.freelancepilot.domain.model.Alert;
import com.freelancepilot.domain.model.AlertSeverity;
import com.freelancepilot.domain.model.DashboardSnapshot;
import com.freelancepilot.domain.model.LegalStatus;
import com.freelancepilot.domain.model.Mission;
import com.freelancepilot.domain.model.MissionStatus;
import com.freelancepilot.domain.model.Profile;
import com.freelancepilot.domain.port.in.AlertUseCase;
import com.freelancepilot.domain.port.in.DashboardUseCase;
import com.freelancepilot.domain.port.in.ProfileUseCase;
import com.freelancepilot.domain.port.out.Clock;
import com.freelancepilot.domain.port.out.MissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class AlertService implements AlertUseCase {

    private static final BigDecimal CEILING_WARNING = new BigDecimal("0.80");
    private static final BigDecimal CEILING_CRITICAL = new BigDecimal("0.95");
    private static final long OVERDUE_THRESHOLD_DAYS = 15;

    private final MissionRepository missions;
    private final ProfileUseCase profileUseCase;
    private final DashboardUseCase dashboardUseCase;
    private final Clock clock;

    public AlertService(MissionRepository missions,
                        ProfileUseCase profileUseCase,
                        DashboardUseCase dashboardUseCase,
                        Clock clock) {
        this.missions = missions;
        this.profileUseCase = profileUseCase;
        this.dashboardUseCase = dashboardUseCase;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Alert> generate(UUID userId) {
        Profile profile = profileUseCase.getProfile(userId);
        DashboardSnapshot dashboard = dashboardUseCase.snapshotFor(userId);
        LocalDate today = clock.today();

        List<Alert> alerts = new ArrayList<>();

        // 1. Dépassement seuil micro
        if (profile.legalStatus() == LegalStatus.MICRO_ENTREPRENEUR) {
            BigDecimal ratio = dashboard.ceilingUsageRatio();
            if (ratio.compareTo(CEILING_CRITICAL) >= 0) {
                alerts.add(new Alert(
                        "MICRO_CEILING_CRITICAL",
                        AlertSeverity.CRITICAL,
                        "Plafond micro atteint",
                        "Vous êtes à " + toPercent(ratio) + "% du plafond (" + dashboard.microCeiling() + "€). Envisagez un changement de statut.",
                        null,
                        null
                ));
            } else if (ratio.compareTo(CEILING_WARNING) >= 0) {
                alerts.add(new Alert(
                        "MICRO_CEILING_WARNING",
                        AlertSeverity.WARNING,
                        "Vous approchez du plafond micro",
                        "CA encaissé : " + toPercent(ratio) + "% du plafond (" + dashboard.microCeiling() + "€).",
                        null,
                        null
                ));
            }
        }

        // 2. Missions impayées en retard
        for (Mission m : missions.findAllByUserId(userId)) {
            if (m.status() == MissionStatus.INVOICED
                    && m.expectedPaymentDate() != null
                    && m.expectedPaymentDate().isBefore(today)) {
                long overdue = ChronoUnit.DAYS.between(m.expectedPaymentDate(), today);
                AlertSeverity severity = overdue > OVERDUE_THRESHOLD_DAYS
                        ? AlertSeverity.CRITICAL
                        : AlertSeverity.WARNING;
                alerts.add(new Alert(
                        "MISSION_OVERDUE",
                        severity,
                        "Paiement en retard : " + m.clientName(),
                        "Facture attendue le " + m.expectedPaymentDate() + " (" + overdue + " j de retard).",
                        m.expectedPaymentDate(),
                        m.id()
                ));
            }
        }

        // 3. Rappel déclaration trimestrielle / mensuelle URSSAF
        LocalDate nextDeclaration = nextUrssafDeadline(today);
        long daysUntilDeclaration = ChronoUnit.DAYS.between(today, nextDeclaration);
        if (daysUntilDeclaration <= 7) {
            alerts.add(new Alert(
                    "URSSAF_DECLARATION_REMINDER",
                    daysUntilDeclaration <= 2 ? AlertSeverity.WARNING : AlertSeverity.INFO,
                    "Déclaration URSSAF approche",
                    "Prochaine échéance estimée le " + nextDeclaration + " (dans " + daysUntilDeclaration + " j).",
                    nextDeclaration,
                    null
            ));
        }

        return alerts;
    }

    private static String toPercent(BigDecimal ratio) {
        return ratio.multiply(new BigDecimal("100")).setScale(0, java.math.RoundingMode.HALF_UP).toPlainString();
    }

    /**
     * Approximation : URSSAF micro en mensuel, échéance ~= dernier jour du mois suivant.
     * Suffisant pour un rappel indicatif dans la V1.
     */
    private static LocalDate nextUrssafDeadline(LocalDate today) {
        LocalDate candidate = today.withDayOfMonth(1).plusMonths(1).minusDays(1);
        if (!candidate.isAfter(today)) {
            candidate = candidate.plusMonths(1);
            candidate = candidate.withDayOfMonth(candidate.lengthOfMonth());
        }
        // Si on est en début d'année civile, bumper vers fin janvier typique
        if (candidate.getMonth() == Month.JANUARY && candidate.getDayOfMonth() < 28) {
            candidate = candidate.withDayOfMonth(candidate.lengthOfMonth());
        }
        return candidate;
    }
}
