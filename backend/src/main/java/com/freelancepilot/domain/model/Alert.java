package com.freelancepilot.domain.model;

import java.time.LocalDate;
import java.util.UUID;

public record Alert(
        String code,
        AlertSeverity severity,
        String title,
        String message,
        LocalDate dueDate,
        UUID relatedMissionId
) {
    public static Alert info(String code, String title, String message) {
        return new Alert(code, AlertSeverity.INFO, title, message, null, null);
    }

    public static Alert warning(String code, String title, String message) {
        return new Alert(code, AlertSeverity.WARNING, title, message, null, null);
    }

    public static Alert critical(String code, String title, String message) {
        return new Alert(code, AlertSeverity.CRITICAL, title, message, null, null);
    }
}
