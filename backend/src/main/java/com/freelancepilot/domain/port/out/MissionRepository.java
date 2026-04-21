package com.freelancepilot.domain.port.out;

import com.freelancepilot.domain.model.Mission;
import com.freelancepilot.domain.model.MissionStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MissionRepository {
    Mission save(Mission mission);
    Optional<Mission> findByIdAndUserId(UUID id, UUID userId);
    List<Mission> findAllByUserId(UUID userId);
    long countByUserIdAndStatusIn(UUID userId, List<MissionStatus> statuses);
    void deleteByIdAndUserId(UUID id, UUID userId);
}
