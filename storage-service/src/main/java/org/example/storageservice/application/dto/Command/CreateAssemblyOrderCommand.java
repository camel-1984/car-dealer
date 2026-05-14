package org.example.storageservice.application.dto.Command;

import org.example.storageservice.domain.enums.SourceOrderType;

import java.util.Set;
import java.util.UUID;

public record CreateAssemblyOrderCommand(
        UUID sourceOrderId,
        SourceOrderType sourceOrderType,
        UUID carId,
        UUID modelId,
        Set<UUID> requiredPartIds,
        UUID assigneeId
) {
}
