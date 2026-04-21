package com.freelancepilot.infrastructure.persistence.adapter;

import com.freelancepilot.domain.model.Mission;
import com.freelancepilot.domain.model.MissionStatus;
import com.freelancepilot.domain.port.out.MissionRepository;
import com.freelancepilot.infrastructure.persistence.jpa.MissionJpaRepository;
import com.freelancepilot.infrastructure.persistence.mapper.MissionEntityMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class MissionRepositoryAdapter implements MissionRepository {

    private final MissionJpaRepository jpa;

    public MissionRepositoryAdapter(MissionJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Mission save(Mission mission) {
        return MissionEntityMapper.toDomain(jpa.save(MissionEntityMapper.toEntity(mission)));
    }

    @Override
    public Optional<Mission> findByIdAndUserId(UUID id, UUID userId) {
        return jpa.findByIdAndUserId(id, userId).map(MissionEntityMapper::toDomain);
    }

    @Override
    public List<Mission> findAllByUserId(UUID userId) {
        return jpa.findAllByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(MissionEntityMapper::toDomain)
                .toList();
    }

    @Override
    public long countByUserIdAndStatusIn(UUID userId, List<MissionStatus> statuses) {
        return jpa.countByUserIdAndStatusIn(userId, statuses);
    }

    @Override
    @Transactional
    public void deleteByIdAndUserId(UUID id, UUID userId) {
        jpa.deleteByIdAndUserId(id, userId);
    }
}
