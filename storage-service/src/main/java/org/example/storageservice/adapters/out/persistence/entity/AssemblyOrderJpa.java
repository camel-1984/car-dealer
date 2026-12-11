package org.example.storageservice.adapters.out.persistence.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import org.example.storageservice.domain.enums.AssemblyOrderStatus;
import org.example.storageservice.domain.enums.SourceOrderType;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Getter
@Table(name = "assembly_orders")
public class AssemblyOrderJpa extends BaseJpa {

    @Column(name = "source_order_id", nullable = false)
    private UUID sourceOrderId;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_order_type", nullable = false)
    private SourceOrderType sourceOrderType;

    @Column(name = "car_id")
    private UUID carId;

    @Column(name = "model_id")
    private UUID modelId;

    @ElementCollection
    @CollectionTable(
            name = "assembly_order_required_parts",
            joinColumns = @JoinColumn(name = "assembly_order_id")
    )
    @Column(name = "part_id", nullable = false)
    private Set<UUID> requiredPartIds = new HashSet<>();

    @Column(name = "assignee_id")
    private UUID assigneeId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AssemblyOrderStatus status;

    public AssemblyOrderJpa(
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
        super(id);
        this.sourceOrderId = sourceOrderId;
        this.sourceOrderType = sourceOrderType;
        this.carId = carId;
        this.modelId = modelId;
        this.assigneeId = assigneeId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.status = status;
        this.removed = removed;

        if (requiredPartIds != null) {
            this.requiredPartIds.addAll(requiredPartIds);
        }
    }

    protected AssemblyOrderJpa() {}
}
