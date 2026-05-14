package org.example.orderservice.application.dto.Result;

import org.example.orderservice.domain.enums.OrderStockStatus;

import java.util.UUID;

public record OrderStockResult(
        UUID id,
        UUID clientId,
        UUID managerId,
        UUID carId,
        OrderStockStatus status
) {
}

