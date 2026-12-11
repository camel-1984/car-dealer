package org.example.orderservice.adapters.out.persistence.mapper;

import org.example.orderservice.adapters.out.persistence.entity.UserJpa;
import org.example.orderservice.domain.model.entity.User;

public final class UserPersistenceMapper {

    private UserPersistenceMapper() {
    }

    public static UserJpa toJpa(User user) {
        return new UserJpa(user.getId(), user.getRole());
    }

    public static User toDomain(UserJpa userJpa) {
        return new User(userJpa.getId(), userJpa.getRole());
    }
}

