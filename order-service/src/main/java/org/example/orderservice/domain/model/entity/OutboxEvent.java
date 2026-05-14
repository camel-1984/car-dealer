package org.example.orderservice.domain.model.entity;

import lombok.Getter;
import org.example.orderservice.domain.enums.OutboxEventStatus;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Getter
public final class OutboxEvent {
    private final UUID id;
    private final UUID aggregateId;
    private final String aggregateType;
    private final String eventType;
    private final String routingKey;
    private final String payload;
    private OutboxEventStatus status;
    private int attempts;
    private String lastError;
    private final Instant createdAt;
    private Instant publishedAt;

    public static OutboxEvent create(
            UUID aggregateId,
            String aggregateType,
            String eventType,
            String routingKey,
            String payload
    ) {
        return new OutboxEvent(
                UUID.randomUUID(),
                aggregateId,
                aggregateType,
                eventType,
                routingKey,
                payload,
                OutboxEventStatus.NEW,
                0,
                null,
                Instant.now(),
                null
        );
    }

    public OutboxEvent(
            UUID id,
            UUID aggregateId,
            String aggregateType,
            String eventType,
            String routingKey,
            String payload,
            OutboxEventStatus status,
            int attempts,
            String lastError,
            Instant createdAt,
            Instant publishedAt
    ) {
        this.id = Objects.requireNonNull(id, "id cannot be null");
        this.aggregateId = Objects.requireNonNull(aggregateId, "aggregateId cannot be null");
        this.aggregateType = requireText(aggregateType, "aggregateType");
        this.eventType = requireText(eventType, "eventType");
        this.routingKey = requireText(routingKey, "routingKey");
        this.payload = requireText(payload, "payload");
        this.status = Objects.requireNonNull(status, "status cannot be null");
        this.attempts = attempts;
        this.lastError = lastError;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt cannot be null");
        this.publishedAt = publishedAt;
    }

    private static String requireText(String value, String name) {
        Objects.requireNonNull(value, name + " cannot be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " cannot be blank");
        }
        return value;
    }

    public void markPublished() {
        this.status = OutboxEventStatus.PUBLISHED;
        this.publishedAt = Instant.now();
        this.lastError = null;
    }

    public void markFailed(String error) {
        this.status = OutboxEventStatus.FAILED;
        this.attempts += 1;
        this.lastError = error;
    }
}
