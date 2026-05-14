package org.example.storageservice.application.event;

import java.time.Instant;
import java.util.UUID;

public record OrderRejectedEvent(
        UUID eventId,
        UUID orderId,
        SourceOrderType orderType,
        String traceId,
        UUID assemblyOrderId,
        String reason,
        Instant occurredAt
) {
    public static OrderRejectedEvent create(
            UUID orderId,
            SourceOrderType orderType,
            String traceId,
            UUID assemblyOrderId,
            String reason
    ) {
        return new OrderRejectedEvent(
                UUID.randomUUID(),
                orderId,
                orderType,
                traceId,
                assemblyOrderId,
                reason,
                Instant.now()
        );
    }
}
