package com.freelancepilot.infrastructure.web.controller;

import com.freelancepilot.domain.model.Profile;
import com.freelancepilot.domain.port.in.ProfileUseCase;
import com.freelancepilot.infrastructure.security.CurrentUser;
import com.freelancepilot.infrastructure.web.dto.ProfileDtos;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final ProfileUseCase profileUseCase;

    public ProfileController(ProfileUseCase profileUseCase) {
        this.profileUseCase = profileUseCase;
    }

    @GetMapping
    public ResponseEntity<ProfileDtos.ProfileResponse> getMyProfile() {
        Profile p = profileUseCase.getProfile(CurrentUser.requireId());
        return ResponseEntity.ok(ProfileDtos.ProfileResponse.from(p));
    }

    @PostMapping
    public ResponseEntity<ProfileDtos.ProfileResponse> create(@Valid @RequestBody ProfileDtos.UpsertProfileRequest body) {
        return ResponseEntity.ok(ProfileDtos.ProfileResponse.from(upsert(body)));
    }

    @PutMapping
    public ResponseEntity<ProfileDtos.ProfileResponse> update(@Valid @RequestBody ProfileDtos.UpsertProfileRequest body) {
        return ResponseEntity.ok(ProfileDtos.ProfileResponse.from(upsert(body)));
    }

    private Profile upsert(ProfileDtos.UpsertProfileRequest body) {
        return profileUseCase.upsertProfile(CurrentUser.requireId(),
                new ProfileUseCase.UpsertProfileCommand(
                        body.legalStatus(),
                        body.activityCategory(),
                        body.defaultDailyRate(),
                        body.chargesRate(),
                        body.incomeTaxRate(),
                        body.vatLiable(),
                        body.activityStartDate()
                ));
    }
}
