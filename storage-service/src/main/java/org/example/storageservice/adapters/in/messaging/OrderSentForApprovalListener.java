package org.example.storageservice.adapters.in.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.storageservice.application.event.OrderSentForApprovalEvent;
import org.example.storageservice.application.service.StorageOrderApprovalService;
import org.example.storageservice.config.messaging.RabbitMqConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderSentForApprovalListener {

    private final StorageOrderApprovalService storageOrderApprovalService;

    @RabbitListener(queues = RabbitMqConfig.ORDER_SENT_FOR_APPROVAL_QUEUE)
    public void onMessage(OrderSentForApprovalEvent event) {
        log.info("Received order approval request. orderId={}, orderType={}", event.orderId(), event.orderType());
        storageOrderApprovalService.handleOrderSentForApproval(event);
    }
}
