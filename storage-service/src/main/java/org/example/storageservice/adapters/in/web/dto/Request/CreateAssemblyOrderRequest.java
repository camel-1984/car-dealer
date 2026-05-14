package org.example.storageservice.adapters.in.web.dto.Request;

import jakarta.validation.constraints.NotNull;
import org.example.storageservice.domain.enums.SourceOrderType;

import java.util.Set;
import java.util.UUID;

public record CreateAssemblyOrderRequest(
        @NotNull UUID sourceOrderId,
        @NotNull SourceOrderType sourceOrderType,
        UUID carId,
        UUID modelId,
        @NotNull Set<UUID> requiredPartIds,
        UUID assigneeId
) {
}
