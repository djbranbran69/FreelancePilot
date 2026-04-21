package com.freelancepilot.infrastructure.web.controller;

import com.freelancepilot.domain.port.in.ChargesSimulationUseCase;
import com.freelancepilot.infrastructure.security.CurrentUser;
import com.freelancepilot.infrastructure.web.dto.ChargesDtos;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/charges")
public class ChargesController {

    private final ChargesSimulationUseCase useCase;

    public ChargesController(ChargesSimulationUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping("/simulation")
    public ResponseEntity<ChargesDtos.ChargesSimulationResponse> simulate(
            @RequestParam(value = "revenue", required = false) BigDecimal customRevenue) {
        return ResponseEntity.ok(ChargesDtos.ChargesSimulationResponse.from(
                useCase.simulate(CurrentUser.requireId(), customRevenue)));
    }
}
