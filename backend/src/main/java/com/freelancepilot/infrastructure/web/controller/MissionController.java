package com.freelancepilot.infrastructure.web.controller;

import com.freelancepilot.domain.port.in.MissionUseCase;
import com.freelancepilot.infrastructure.security.CurrentUser;
import com.freelancepilot.infrastructure.web.dto.MissionDtos;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/missions")
public class MissionController {

    private final MissionUseCase missions;

    public MissionController(MissionUseCase missions) {
        this.missions = missions;
    }

    @GetMapping
    public ResponseEntity<List<MissionDtos.MissionResponse>> list() {
        return ResponseEntity.ok(
                missions.list(CurrentUser.requireId()).stream()
                        .map(MissionDtos.MissionResponse::from)
                        .toList()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<MissionDtos.MissionResponse> get(@PathVariable UUID id) {
        return ResponseEntity.ok(MissionDtos.MissionResponse.from(
                missions.get(CurrentUser.requireId(), id)));
    }

    @PostMapping
    public ResponseEntity<MissionDtos.MissionResponse> create(@Valid @RequestBody MissionDtos.UpsertMissionRequest body) {
        return ResponseEntity.ok(MissionDtos.MissionResponse.from(
                missions.create(CurrentUser.requireId(), toCommand(body))));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MissionDtos.MissionResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody MissionDtos.UpsertMissionRequest body) {
        return ResponseEntity.ok(MissionDtos.MissionResponse.from(
                missions.update(CurrentUser.requireId(), id, toCommand(body))));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        missions.delete(CurrentUser.requireId(), id);
        return ResponseEntity.noContent().build();
    }

    private static MissionUseCase.UpsertMissionCommand toCommand(MissionDtos.UpsertMissionRequest body) {
        return new MissionUseCase.UpsertMissionCommand(
                body.clientName(),
                body.dailyRate(),
                body.plannedDays(),
                body.completedDays(),
                body.expectedPaymentDate(),
                body.status(),
                body.notes()
        );
    }
}
