package org.example.orderservice.adapters.in.messaging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.orderservice.application.event.OrderApprovedEvent;
import org.example.orderservice.application.event.OrderRejectedEvent;
import org.example.orderservice.application.service.OrderStorageApprovalResultService;
import org.example.orderservice.config.messaging.RabbitMqConfig;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Slf4j
@Component
@RequiredArgsConstructor
public class StorageApprovalResultListener {

    private final ObjectMapper objectMapper;
    private final OrderStorageApprovalResultService orderStorageApprovalResultService;

    @RabbitListener(queues = RabbitMqConfig.STORAGE_APPROVAL_RESULTS_QUEUE)
    public void onMessage(Message message) throws Exception {
        String payload = new String(message.getBody(), StandardCharsets.UTF_8);
        JsonNode node = objectMapper.readTree(payload);
        if (node.hasNonNull("reason")) {
            OrderRejectedEvent event = objectMapper.treeToValue(node, OrderRejectedEvent.class);
            log.info("Received rejected event. orderId={}, type={}", event.orderId(), event.orderType());
            orderStorageApprovalResultService.handleRejected(event);
            return;
        }

        OrderApprovedEvent event = objectMapper.treeToValue(node, OrderApprovedEvent.class);
        log.info("Received approved event. orderId={}, type={}", event.orderId(), event.orderType());
        orderStorageApprovalResultService.handleApproved(event);
    }
}
