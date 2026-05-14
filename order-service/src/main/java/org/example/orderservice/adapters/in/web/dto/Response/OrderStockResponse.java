package org.example.orderservice.adapters.in.web.dto.Response;

import org.example.orderservice.domain.enums.OrderStockStatus;

import java.util.UUID;

public record OrderStockResponse (
            UUID id,
            UUID clientId,
            UUID managerId,
            UUID carId,
            OrderStockStatus status
) {
}

