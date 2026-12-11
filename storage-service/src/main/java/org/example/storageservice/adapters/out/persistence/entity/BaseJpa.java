package org.example.storageservice.adapters.out.persistence.entity;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@MappedSuperclass
public abstract class BaseJpa {

    @Id
    @Column(name = "id", nullable = false)
    protected UUID id;

    @Column(name = "created_at", nullable = false)
    protected Instant createdAt;

    @Column(name = "updated_at")
    protected Instant updatedAt;

    @Column(name = "removed", nullable = false)
    protected boolean removed;

    protected BaseJpa(UUID id) {
        this.id = id;
        this.createdAt = Instant.now();
        this.updatedAt = null;
        this.removed = false;
    }

    @PrePersist
    protected void prePersist() {
        createdAt = Instant.now();
    }

    @PreUpdate
    protected void preUpdate() {
        updatedAt = Instant.now();
    }

    public void markRemoved() {
        this.removed = true;
    }

    protected BaseJpa() {}

}
