package org.example.orderservice.application.dto.Command;

import java.util.Map;
import java.util.UUID;

public record CreateOrderCustomCommand(
        UUID modelId,
        Map<String, UUID> selectedParts
) {
}
