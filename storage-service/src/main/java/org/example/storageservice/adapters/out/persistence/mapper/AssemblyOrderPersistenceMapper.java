package org.example.storageservice.adapters.out.persistence.mapper;

import org.example.storageservice.adapters.out.persistence.entity.AssemblyOrderJpa;
import org.example.storageservice.domain.model.entity.AssemblyOrder;

public final class AssemblyOrderPersistenceMapper {

    private AssemblyOrderPersistenceMapper() {
    }

    public static AssemblyOrderJpa toJpa(AssemblyOrder order) {
        return new AssemblyOrderJpa(
                order.getId(),
                order.getSourceOrderId(),
                order.getSourceOrderType(),
                order.getCarId(),
                order.getModelId(),
                order.getRequiredPartIds(),
                order.getAssigneeId(),
                order.getCreatedAt(),
                order.getUpdatedAt(),
                order.getStatus(),
                order.isRemoved()
        );
    }


    public static AssemblyOrder toDomain(AssemblyOrderJpa order) {
        return new AssemblyOrder(
                order.getId(),
                order.getSourceOrderId(),
                order.getSourceOrderType(),
                order.getCarId(),
                order.getModelId(),
                order.getRequiredPartIds(),
                order.getAssigneeId(),
                order.getCreatedAt(),
                order.getUpdatedAt(),
                order.getStatus(),
                order.isRemoved()
        );
    }
}
