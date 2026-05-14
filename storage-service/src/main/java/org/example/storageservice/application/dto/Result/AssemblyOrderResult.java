package org.example.storageservice.application.dto.Result;

import org.example.storageservice.domain.enums.AssemblyOrderStatus;
import org.example.storageservice.domain.enums.SourceOrderType;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record AssemblyOrderResult(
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
}
