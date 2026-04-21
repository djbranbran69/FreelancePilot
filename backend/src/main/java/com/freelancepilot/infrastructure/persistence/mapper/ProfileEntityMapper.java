package com.freelancepilot.infrastructure.persistence.mapper;

import com.freelancepilot.domain.model.Profile;
import com.freelancepilot.infrastructure.persistence.entity.ProfileEntity;

public final class ProfileEntityMapper {
    private ProfileEntityMapper() {}

    public static ProfileEntity toEntity(Profile p) {
        return new ProfileEntity(
                p.id(),
                p.userId(),
                p.legalStatus(),
                p.activityCategory(),
                p.defaultDailyRate(),
                p.chargesRate(),
                p.incomeTaxRate(),
                p.vatLiable(),
                p.activityStartDate(),
                p.createdAt(),
                p.updatedAt()
        );
    }

    public static Profile toDomain(ProfileEntity e) {
        return new Profile(
                e.getId(),
                e.getUserId(),
                e.getLegalStatus(),
                e.getActivityCategory(),
                e.getDefaultDailyRate(),
                e.getChargesRate(),
                e.getIncomeTaxRate(),
                e.isVatLiable(),
                e.getActivityStartDate(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }
}
