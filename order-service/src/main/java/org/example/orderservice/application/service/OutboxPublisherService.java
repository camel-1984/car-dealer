package org.example.orderservice.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.orderservice.application.port.out.OutboxEventRepository;
import org.example.orderservice.config.messaging.RabbitMqConfig;
import org.example.orderservice.domain.enums.OutboxEventStatus;
import org.example.orderservice.domain.model.entity.OutboxEvent;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OutboxPublisherService {

    private final OutboxEventRepository outboxEventRepository;
    private final RabbitTemplate rabbitTemplate;

    @Value("${outbox.publisher.enabled:true}")
    private boolean enabled;

    @Value("${outbox.publisher.batch-size:50}")
    private int batchSize;

    @Scheduled(fixedDelayString = "${outbox.publisher.fixed-delay-ms:3000}")
    @Transactional
    public void publishPendingEventsOnSchedule() {
        if (!enabled) {
            return;
        }
        publishPendingEvents();
    }

    @Transactional
    public void publishPendingEvents() {
        List<OutboxEvent> events = outboxEventRepository.findByStatusInOrderByCreatedAtAsc(
                List.of(OutboxEventStatus.NEW, OutboxEventStatus.FAILED),
                batchSize
        );

        for (OutboxEvent event : events) {
            try {
                Message message = MessageBuilder.withBody(event.getPayload().getBytes(StandardCharsets.UTF_8))
                        .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                        .build();
                rabbitTemplate.send(RabbitMqConfig.ORDER_EVENTS_EXCHANGE, event.getRoutingKey(), message);
                event.markPublished();
            } catch (Exception exception) {
                String message = exception.getMessage();
                event.markFailed(message == null ? "unknown publish error" : message);
                log.error("Failed to publish outbox event {}", event.getId(), exception);
            }
            outboxEventRepository.save(event);
        }
    }
}
