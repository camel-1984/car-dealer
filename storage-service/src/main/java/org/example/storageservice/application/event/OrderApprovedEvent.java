package org.example.storageservice.application.event;

import java.time.Instant;
import java.util.UUID;

public record OrderApprovedEvent(
        UUID eventId,
        UUID orderId,
        SourceOrderType orderType,
        String traceId,
        UUID assemblyOrderId,
        Instant occurredAt
) {
    public static OrderApprovedEvent create(
            UUID orderId,
            SourceOrderType orderType,
            String traceId,
            UUID assemblyOrderId
    ) {
        return new OrderApprovedEvent(
                UUID.randomUUID(),
                orderId,
                orderType,
                traceId,
                assemblyOrderId,
                Instant.now()
        );
    }
}
