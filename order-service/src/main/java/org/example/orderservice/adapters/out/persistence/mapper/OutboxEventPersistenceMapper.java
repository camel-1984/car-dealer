package org.example.orderservice.adapters.out.persistence.mapper;

import org.example.orderservice.adapters.out.persistence.entity.OutboxEventJpa;
import org.example.orderservice.domain.model.entity.OutboxEvent;

public final class OutboxEventPersistenceMapper {

    private OutboxEventPersistenceMapper() {
    }

    public static OutboxEventJpa toJpa(OutboxEvent event) {
        return new OutboxEventJpa(
                event.getId(),
                event.getAggregateId(),
                event.getAggregateType(),
                event.getEventType(),
                event.getRoutingKey(),
                event.getPayload(),
                event.getStatus(),
                event.getAttempts(),
                event.getLastError(),
                event.getCreatedAt(),
                event.getPublishedAt()
        );
    }

    public static OutboxEvent toDomain(OutboxEventJpa event) {
        return new OutboxEvent(
                event.getId(),
                event.getAggregateId(),
                event.getAggregateType(),
                event.getEventType(),
                event.getRoutingKey(),
                event.getPayload(),
                event.getStatus(),
                event.getAttempts(),
                event.getLastError(),
                event.getCreatedAt(),
                event.getPublishedAt()
        );
    }
}
