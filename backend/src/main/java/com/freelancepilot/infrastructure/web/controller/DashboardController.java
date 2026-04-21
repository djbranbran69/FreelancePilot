package com.freelancepilot.infrastructure.web.controller;

import com.freelancepilot.domain.port.in.DashboardUseCase;
import com.freelancepilot.infrastructure.security.CurrentUser;
import com.freelancepilot.infrastructure.web.dto.DashboardDtos;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardUseCase dashboard;

    public DashboardController(DashboardUseCase dashboard) {
        this.dashboard = dashboard;
    }

    @GetMapping
    public ResponseEntity<DashboardDtos.DashboardResponse> getSnapshot() {
        return ResponseEntity.ok(DashboardDtos.DashboardResponse.from(
                dashboard.snapshotFor(CurrentUser.requireId())));
    }
}
