package org.example.storageservice.application.event;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record OrderSentForApprovalEvent(
        UUID eventId,
        UUID orderId,
        SourceOrderType orderType,
        String traceId,
        UUID carId,
        UUID modelId,
        Set<UUID> partIds,
        Instant occurredAt
) {
    public static OrderSentForApprovalEvent stock(UUID orderId, UUID carId, String traceId) {
        return new OrderSentForApprovalEvent(
                UUID.randomUUID(),
                orderId,
                SourceOrderType.STOCK,
                traceId,
                carId,
                null,
                Set.of(),
                Instant.now()
        );
    }

    public static OrderSentForApprovalEvent custom(
            UUID orderId,
            UUID modelId,
            Set<UUID> partIds,
            String traceId
    ) {
        return new OrderSentForApprovalEvent(
                UUID.randomUUID(),
                orderId,
                SourceOrderType.CUSTOM,
                traceId,
                null,
                modelId,
                partIds == null ? Set.of() : Set.copyOf(partIds),
                Instant.now()
        );
    }
}
