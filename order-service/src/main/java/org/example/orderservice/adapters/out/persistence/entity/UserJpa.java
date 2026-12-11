package org.example.orderservice.adapters.out.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import org.example.orderservice.domain.enums.UserRole;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
public class UserJpa extends BaseJpa {

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id")
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "role_name", nullable = false)
    private Set<UserRole> role = new HashSet<>();

    public UserJpa(UUID id, Set<UserRole> role) {
        super(id);
        if (role != null) {
            role.forEach(this::addRole);
        }
    }

    public void addRole(UserRole role) {
        this.role.add(role);
    }

    protected UserJpa() {}
}
