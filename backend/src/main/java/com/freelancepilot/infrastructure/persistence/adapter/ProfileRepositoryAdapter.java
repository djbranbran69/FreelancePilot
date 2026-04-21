package com.freelancepilot.infrastructure.persistence.adapter;

import com.freelancepilot.domain.model.Profile;
import com.freelancepilot.domain.port.out.ProfileRepository;
import com.freelancepilot.infrastructure.persistence.jpa.ProfileJpaRepository;
import com.freelancepilot.infrastructure.persistence.mapper.ProfileEntityMapper;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class ProfileRepositoryAdapter implements ProfileRepository {

    private final ProfileJpaRepository jpa;

    public ProfileRepositoryAdapter(ProfileJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Profile save(Profile profile) {
        return ProfileEntityMapper.toDomain(jpa.save(ProfileEntityMapper.toEntity(profile)));
    }

    @Override
    public Optional<Profile> findByUserId(UUID userId) {
        return jpa.findByUserId(userId).map(ProfileEntityMapper::toDomain);
    }
}
