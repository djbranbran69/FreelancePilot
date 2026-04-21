package com.freelancepilot.infrastructure.web.dto;

import com.freelancepilot.domain.model.Alert;
import com.freelancepilot.domain.model.AlertSeverity;

import java.time.LocalDate;
import java.util.UUID;

public final class AlertDtos {
    private AlertDtos() {}

    public record AlertResponse(
            String code,
            AlertSeverity severity,
            String title,
            String message,
            LocalDate dueDate,
            UUID relatedMissionId
    ) {
        public static AlertResponse from(Alert a) {
            return new AlertResponse(a.code(), a.severity(), a.title(), a.message(), a.dueDate(), a.relatedMissionId());
        }
    }
}
