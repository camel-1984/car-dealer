package org.example.orderservice.application.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.example.orderservice.application.event.OrderSentForApprovalEvent;
import org.example.orderservice.application.port.in.OutboxUseCase;
import org.example.orderservice.application.port.out.OutboxEventRepository;
import org.example.orderservice.domain.exception.DomainValidationException;
import org.example.orderservice.domain.model.entity.OrderCustom;
import org.example.orderservice.domain.model.entity.OrderStock;
import org.example.orderservice.domain.model.entity.OutboxEvent;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OutboxService implements OutboxUseCase {

    private static final String ORDER_SENT_FOR_APPROVAL_ROUTING_KEY = "order.sent-for-approval";
    private static final String ORDER_SENT_FOR_APPROVAL_EVENT_TYPE = "OrderSentForApproval";
    private static final String ORDER_STOCK_AGGREGATE_TYPE = "ORDER_STOCK";
    private static final String ORDER_CUSTOM_AGGREGATE_TYPE = "ORDER_CUSTOM";

    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    public void create(OrderCustom order) {
        var event = OrderSentForApprovalEvent.custom(order.getId(),
                order.getConfiguration().modelId(),
                new HashSet<>(order.getConfiguration().selectedPartIds().values()));

        save(order.getId(), ORDER_CUSTOM_AGGREGATE_TYPE, event);
    }

    public void create(OrderStock order) {
        var event = OrderSentForApprovalEvent.stock(order.getId(),
                order.getCarId());

        save(order.getId(), ORDER_STOCK_AGGREGATE_TYPE, event);
    }

    private void save(UUID aggregateId, String aggregateType, OrderSentForApprovalEvent event) {
        OutboxEvent outboxEvent = OutboxEvent.create(
                aggregateId,
                aggregateType,
                ORDER_SENT_FOR_APPROVAL_EVENT_TYPE,
                ORDER_SENT_FOR_APPROVAL_ROUTING_KEY,
                toJson(event)
        );

        outboxEventRepository.save(outboxEvent);
    }

    private String toJson(OrderSentForApprovalEvent event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException exception) {
            throw new DomainValidationException("Cannot serialize outbox event payload");
        }
    }
}
