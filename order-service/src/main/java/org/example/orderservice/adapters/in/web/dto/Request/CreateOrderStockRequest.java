package org.example.orderservice.adapters.in.web.dto.Request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateOrderStockRequest (
        @NotNull UUID carId
) {
}

