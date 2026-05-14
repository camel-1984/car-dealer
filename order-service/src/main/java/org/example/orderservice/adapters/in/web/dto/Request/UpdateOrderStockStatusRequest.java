package org.example.orderservice.adapters.in.web.dto.Request;

import jakarta.validation.constraints.NotNull;
import org.example.orderservice.domain.enums.OrderStockStatus;

public record UpdateOrderStockStatusRequest(
        @NotNull OrderStockStatus status
) {
}
