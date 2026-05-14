package org.example.orderservice.adapters.in.web.dto.Response;

import org.example.orderservice.domain.enums.OrderCustomStatus;

import java.util.Map;
import java.util.UUID;

public record OrderCustomResponse (
            UUID id,
            UUID clientId,
            UUID managerId,
            UUID modelId,
            Map<String, UUID> selectedParts,
            OrderCustomStatus status
) {
}

