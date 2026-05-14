package org.example.orderservice.domain.enums;

public enum OrderStockStatus {
    CREATED,
    APPROVED_BY_MANAGER,
    AWAITING_PAYMENT,
    PAID,
    READY_FOR_PICKUP,
    COMPLETED,
    CANCELLED
}
