package com.freelancepilot.infrastructure.persistence.jpa;

import com.freelancepilot.domain.model.MissionStatus;
import com.freelancepilot.infrastructure.persistence.entity.MissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MissionJpaRepository extends JpaRepository<MissionEntity, UUID> {
    Optional<MissionEntity> findByIdAndUserId(UUID id, UUID userId);
    List<MissionEntity> findAllByUserIdOrderByCreatedAtDesc(UUID userId);
    long countByUserIdAndStatusIn(UUID userId, List<MissionStatus> statuses);
    void deleteByIdAndUserId(UUID id, UUID userId);
}
