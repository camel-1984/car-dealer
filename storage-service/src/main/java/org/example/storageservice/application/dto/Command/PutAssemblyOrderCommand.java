package org.example.storageservice.application.dto.Command;

import org.example.storageservice.domain.enums.AssemblyOrderStatus;

import java.util.Set;
import java.util.UUID;

public record PutAssemblyOrderCommand(
        UUID carId,
        UUID modelId,
        Set<UUID> requiredPartIds,
        UUID assigneeId,
        AssemblyOrderStatus status
) {
}
