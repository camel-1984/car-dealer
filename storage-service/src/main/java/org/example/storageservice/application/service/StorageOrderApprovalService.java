package org.example.storageservice.application.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.example.storageservice.application.event.OrderApprovedEvent;
import org.example.storageservice.application.event.OrderRejectedEvent;
import org.example.storageservice.application.event.OrderSentForApprovalEvent;
import org.example.storageservice.application.port.out.AssemblyOrderRepository;
import org.example.storageservice.application.port.out.CarModelRepository;
import org.example.storageservice.application.port.out.CarPartRepository;
import org.example.storageservice.application.port.out.CarRepository;
import org.example.storageservice.config.messaging.RabbitMqConfig;
import org.example.storageservice.domain.enums.AssemblyOrderStatus;
import org.example.storageservice.domain.enums.SourceOrderType;
import org.example.storageservice.domain.model.entity.AssemblyOrder;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StorageOrderApprovalService {

    private final AssemblyOrderRepository assemblyOrderRepository;
    private final CarRepository carRepository;
    private final CarModelRepository carModelRepository;
    private final CarPartRepository carPartRepository;
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    @Transactional
    public void handleOrderSentForApproval(OrderSentForApprovalEvent event) {
        SourceOrderType sourceOrderType = SourceOrderType.valueOf(event.orderType().name());
        var existingOrder = assemblyOrderRepository.findBySourceOrderIdAndType(event.orderId(), sourceOrderType);
        if (existingOrder.isPresent()) {
            publishResultForExisting(event, existingOrder.get());
            return;
        }

        String validationError = validateReferences(event);
        if (validationError != null) {
            publishRejected(event, null, validationError);
            return;
        }

        AssemblyOrder assemblyOrder = AssemblyOrder.create(
                event.orderId(),
                sourceOrderType,
                event.carId(),
                event.modelId(),
                event.partIds() == null ? Set.of() : event.partIds(),
                null
        );

        assemblyOrder.changeStatus(AssemblyOrderStatus.ASSEMBLED);
        AssemblyOrder saved = assemblyOrderRepository.save(assemblyOrder);
        publishApproved(event, saved.getId());
    }

    private void publishResultForExisting(OrderSentForApprovalEvent event, AssemblyOrder existingOrder) {
        if (existingOrder.getStatus() == AssemblyOrderStatus.ASSEMBLED) {
            publishApproved(event, existingOrder.getId());
            return;
        }
        publishRejected(event, existingOrder.getId(), "Assembly order is not assembled");
    }

    private String validateReferences(OrderSentForApprovalEvent event) {
        if (event.carId() != null && carRepository.findById(event.carId()).isEmpty()) {
            return "Car not found";
        }
        if (event.modelId() != null && carModelRepository.findById(event.modelId()).isEmpty()) {
            return "Car model not found";
        }
        for (UUID partId : event.partIds() == null ? Set.<UUID>of() : event.partIds()) {
            if (carPartRepository.findById(partId).isEmpty()) {
                return "Car part not found: " + partId;
            }
        }
        return null;
    }

    private void publishApproved(OrderSentForApprovalEvent event, UUID assemblyOrderId) {
        OrderApprovedEvent approvedEvent = OrderApprovedEvent.create(
                event.orderId(),
                event.orderType(),
                event.traceId(),
                assemblyOrderId
        );
        sendJson(RabbitMqConfig.ORDER_APPROVED_ROUTING_KEY, approvedEvent);
    }

    private void publishRejected(OrderSentForApprovalEvent event, UUID assemblyOrderId, String reason) {
        OrderRejectedEvent rejectedEvent = OrderRejectedEvent.create(
                event.orderId(),
                event.orderType(),
                event.traceId(),
                assemblyOrderId,
                reason
        );
        sendJson(RabbitMqConfig.ORDER_REJECTED_ROUTING_KEY, rejectedEvent);
    }

    private void sendJson(String routingKey, Object event) {
        try {
            Message message = MessageBuilder.withBody(objectMapper.writeValueAsString(event).getBytes(StandardCharsets.UTF_8))
                    .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                    .setContentEncoding(StandardCharsets.UTF_8.name())
                    .build();
            rabbitTemplate.send(RabbitMqConfig.ORDER_EVENTS_EXCHANGE, routingKey, message);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Cannot serialize storage approval event", exception);
        }
    }
}
