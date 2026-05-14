package org.example.orderservice.domain.model.entity;

import lombok.Getter;
import org.example.orderservice.domain.enums.UserRole;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Getter
public final class User {

    private final UUID id;
    private Set<UserRole> role;

    public static User create(Set<UserRole> role) {
        return new User(UUID.randomUUID(), role);
    }

    public User(UUID id, Set<UserRole> role) {
        Objects.requireNonNull(id, "id is null");
        Objects.requireNonNull(role, "role is null");
        this.id = id;
        this.role = new HashSet<>(role);
    }

    public void changeRole(Set<UserRole> role) {
        Objects.requireNonNull(role, "role cannot be null");
        this.role = new HashSet<>(role);
    }

    public Set<UserRole> getRole() {
        return Set.copyOf(role);
    }

    public boolean hasRole(UserRole role) {
        Objects.requireNonNull(role, "role is null");
        return this.role.contains(role);
    }
}
