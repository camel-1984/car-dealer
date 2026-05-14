package org.example.orderservice.application.dto.Result;

import org.example.orderservice.domain.enums.OrderCustomStatus;

import java.util.Map;
import java.util.UUID;

public record OrderCustomResult(
        UUID id,
        UUID clientId,
        UUID managerId,
        UUID modelId,
        Map<String, UUID> selectedParts,
        OrderCustomStatus status
) {
}

