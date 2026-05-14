package org.example.storageservice.domain.model.entity;

import lombok.Getter;
import org.example.storageservice.domain.enums.AssemblyOrderStatus;
import org.example.storageservice.domain.enums.SourceOrderType;
import org.example.storageservice.domain.exception.DomainValidationException;

import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Getter
public final class AssemblyOrder {
    private final UUID id;
    private final UUID sourceOrderId;
    private final SourceOrderType sourceOrderType;
    private UUID carId;
    private UUID modelId;
    private Set<UUID> requiredPartIds;
    private UUID assigneeId;
    private final Instant createdAt;
    private Instant updatedAt;
    private AssemblyOrderStatus status;
    private boolean removed;

    public static AssemblyOrder create(
            UUID sourceOrderId,
            SourceOrderType sourceOrderType,
            UUID carId,
            UUID modelId,
            Set<UUID> requiredPartIds,
            UUID assigneeId
    ) {
        return new AssemblyOrder(
                UUID.randomUUID(),
                sourceOrderId,
                sourceOrderType,
                carId,
                modelId,
                requiredPartIds,
                assigneeId,
                Instant.now(),
                Instant.now(),
                AssemblyOrderStatus.CREATED,
                false
        );
    }

    public AssemblyOrder(
            UUID id,
            UUID sourceOrderId,
            SourceOrderType sourceOrderType,
            UUID carId,
            UUID modelId,
            Set<UUID> requiredPartIds,
            UUID assigneeId,
            Instant createdAt,
            Instant updatedAt,
            AssemblyOrderStatus status,
            boolean removed
    ) {
        this.id = Objects.requireNonNull(id, "id cannot be null");
        this.sourceOrderId = Objects.requireNonNull(sourceOrderId, "sourceOrderId cannot be null");
        this.sourceOrderType = Objects.requireNonNull(sourceOrderType, "sourceOrderType cannot be null");
        this.requiredPartIds = copyRequiredPartIds(requiredPartIds);
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt cannot be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt cannot be null");
        this.status = Objects.requireNonNull(status, "status cannot be null");
        this.removed = removed;
        validateVehicleReference(carId, modelId);
        this.carId = carId;
        this.modelId = modelId;
        this.assigneeId = assigneeId;
    }

    public void changeStatus(AssemblyOrderStatus status) {
        this.status = Objects.requireNonNull(status, "status cannot be null");
        this.updatedAt = Instant.now();
    }

    public void changeVehicleReference(UUID carId, UUID modelId) {
        validateVehicleReference(carId, modelId);
        this.carId = carId;
        this.modelId = modelId;
        this.updatedAt = Instant.now();
    }

    public void changeRequiredPartIds(Set<UUID> requiredPartIds) {
        this.requiredPartIds = copyRequiredPartIds(requiredPartIds);
        this.updatedAt = Instant.now();
    }

    public void assignEmployee(UUID assigneeId) {
        this.assigneeId = assigneeId;
        this.updatedAt = Instant.now();
    }

    public Set<UUID> getRequiredPartIds() {
        return Set.copyOf(requiredPartIds);
    }

    public void markRemoved() {
        this.removed = true;
        this.updatedAt = Instant.now();
    }

    private Set<UUID> copyRequiredPartIds(Set<UUID> requiredPartIds) {
        Objects.requireNonNull(requiredPartIds, "requiredPartIds cannot be null");

        Set<UUID> copied = new HashSet<>();
        for (UUID partId : requiredPartIds) {
            copied.add(Objects.requireNonNull(partId, "partId cannot be null"));
        }
        return copied;
    }

    private void validateVehicleReference(UUID carId, UUID modelId) {
        if (carId == null && modelId == null) {
            throw new DomainValidationException("Either carId or modelId must be provided");
        }
    }
}
