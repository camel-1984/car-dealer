package org.example.storageservice.adapters.in.web.dto.Request;

import jakarta.validation.constraints.NotNull;
import org.example.storageservice.domain.enums.AssemblyOrderStatus;

import java.util.Set;
import java.util.UUID;

public record PutAssemblyOrderRequest(
        UUID carId,
        UUID modelId,
        @NotNull Set<UUID> requiredPartIds,
        UUID assigneeId,
        @NotNull AssemblyOrderStatus status
) {
}
