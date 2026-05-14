package org.example.orderservice.application.dto.Command;

import java.util.UUID;

public record CreateOrderStockCommand(
        UUID carId
) {
}
