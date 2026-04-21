package com.freelancepilot.infrastructure.web.controller;

import com.freelancepilot.domain.port.in.AlertUseCase;
import com.freelancepilot.infrastructure.security.CurrentUser;
import com.freelancepilot.infrastructure.web.dto.AlertDtos;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {

    private final AlertUseCase alerts;

    public AlertController(AlertUseCase alerts) {
        this.alerts = alerts;
    }

    @GetMapping
    public ResponseEntity<List<AlertDtos.AlertResponse>> list() {
        return ResponseEntity.ok(
                alerts.generate(CurrentUser.requireId()).stream()
                        .map(AlertDtos.AlertResponse::from)
                        .toList()
        );
    }
}
