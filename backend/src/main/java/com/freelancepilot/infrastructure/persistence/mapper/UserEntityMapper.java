package com.freelancepilot.infrastructure.persistence.mapper;

import com.freelancepilot.domain.model.User;
import com.freelancepilot.infrastructure.persistence.entity.UserEntity;

public final class UserEntityMapper {
    private UserEntityMapper() {}

    public static UserEntity toEntity(User u) {
        return new UserEntity(
                u.id(),
                u.email(),
                u.passwordHash(),
                u.fullName(),
                u.createdAt(),
                u.updatedAt()
        );
    }

    public static User toDomain(UserEntity e) {
        return new User(
                e.getId(),
                e.getEmail(),
                e.getPasswordHash(),
                e.getFullName(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }
}
