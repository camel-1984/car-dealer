package org.example.orderservice.domain.enums;

public enum OrderCustomStatus {
    CREATED,
    APPROVED_BY_WAREHOUSE,
    AWAITING_PAYMENT,
    PAID,
    WAITING_DELIVERY,
    READY_FOR_PICKUP,
    COMPLETED,
    CANCELLED
}
