package org.example.storageservice.adapters.in.web.dto.Response;

import org.example.storageservice.domain.enums.AssemblyOrderStatus;
import org.example.storageservice.domain.enums.SourceOrderType;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record AssemblyOrderResponse(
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
