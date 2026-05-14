package org.example.orderservice.adapters.in.web.dto.Request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Map;
import java.util.UUID;

public record CreateOrderCustomRequest (
        @NotNull UUID modelId,
        @NotEmpty Map<String, UUID> selectedParts
) {
}

