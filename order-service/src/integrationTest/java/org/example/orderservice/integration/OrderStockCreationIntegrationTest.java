package org.example.orderservice.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.orderservice.application.authorization.Authorization;
import org.example.orderservice.application.dto.Command.CreateOrderStockCommand;
import org.example.orderservice.application.event.OrderApprovedEvent;
import org.example.orderservice.application.event.OrderSentForApprovalEvent;
import org.example.orderservice.application.port.in.OrderStockUseCase;
import org.example.orderservice.application.port.out.OutboxEventRepository;
import org.example.orderservice.application.port.out.UserRepository;
import org.example.orderservice.application.service.OutboxPublisherService;
import org.example.orderservice.config.messaging.RabbitMqConfig;
import org.example.orderservice.domain.enums.OrderStockStatus;
import org.example.orderservice.domain.enums.OutboxEventStatus;
import org.example.orderservice.domain.enums.UserRole;
import org.example.orderservice.domain.model.entity.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.amqp.rabbit.listener.RabbitListenerEndpointRegistry;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.annotation.DirtiesContext;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public class OrderStockCreationIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16")
            .withDatabaseName("order_db")
            .withUsername("order_user")
            .withPassword("order_password");

    @Container
    static RabbitMQContainer rabbitMQ = new RabbitMQContainer("rabbitmq:3.13-management")
            .withUser("camel", "camel");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.rabbitmq.host", rabbitMQ::getHost);
        registry.add("spring.rabbitmq.port", rabbitMQ::getAmqpPort);
        registry.add("spring.rabbitmq.username", rabbitMQ::getAdminUsername);
        registry.add("spring.rabbitmq.password", rabbitMQ::getAdminPassword);
        registry.add("outbox.publisher.enabled", () -> "false");
    }

    @Autowired
    private OrderStockUseCase orderStockUseCase;

    @Autowired
    private OutboxEventRepository outboxEventRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OutboxPublisherService outboxPublisherService;

    @Autowired
    private RabbitListenerEndpointRegistry rabbitListenerEndpointRegistry;

    @MockitoBean
    private Authorization authorization;

    private User testUser;
    private User manager;

    @BeforeEach
    void setUp() {
        testUser = new User(UUID.randomUUID(), Set.of(UserRole.USER));
        manager = new User(UUID.randomUUID(), Set.of(UserRole.MANAGER));
        userRepository.save(testUser);
        userRepository.save(manager);
        Mockito.doNothing().when(authorization).require(Mockito.any(), Mockito.any());
    }

    @AfterEach
    void tearDown() {
        rabbitListenerEndpointRegistry.stop();
    }

    @Test
    void testCreateOrderStockAndPublishEvent() throws Exception {
        UUID carId = UUID.fromString("30000000-0000-0000-0000-000000000001");

        CreateOrderStockCommand command = new CreateOrderStockCommand(carId);

        var result = orderStockUseCase.createStockOrder(testUser, command);
        assertThat(result).isNotNull();

        orderStockUseCase.updateStockOrderStatus(manager, result.id(), OrderStockStatus.APPROVED_BY_MANAGER);
        orderStockUseCase.updateStockOrderStatus(manager, result.id(), OrderStockStatus.AWAITING_PAYMENT);
        var updated = orderStockUseCase.updateStockOrderStatus(manager, result.id(), OrderStockStatus.PAID);
        assertThat(updated.status()).isEqualTo(OrderStockStatus.PAID);

        outboxPublisherService.publishPendingEvents();

        Message message = rabbitTemplate.receive(RabbitMqConfig.ORDER_SENT_FOR_APPROVAL_QUEUE, 10_000);
        assertThat(message).isNotNull();
        OrderSentForApprovalEvent sentEvent = objectMapper.readValue(message.getBody(), OrderSentForApprovalEvent.class);
        assertThat(sentEvent.orderId()).isEqualTo(result.id());
        assertThat(sentEvent.carId()).isEqualTo(carId);

        OrderApprovedEvent approvedEvent = OrderApprovedEvent.create(
                sentEvent.orderId(),
                sentEvent.orderType(),
                sentEvent.traceId(),
                UUID.randomUUID()
        );
        sendJson(RabbitMqConfig.ORDER_APPROVED_ROUTING_KEY, approvedEvent);

        awaitStockStatus(result.id(), OrderStockStatus.READY_FOR_PICKUP);

        var events = outboxEventRepository.findByStatusInOrderByCreatedAtAsc(List.of(OutboxEventStatus.PUBLISHED), 10);
        assertThat(events).isNotEmpty();
        assertThat(events.get(0).getEventType()).isEqualTo("OrderSentForApproval");
    }

    private void sendJson(String routingKey, Object event) throws Exception {
        Message message = MessageBuilder.withBody(objectMapper.writeValueAsBytes(event))
                .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                .build();
        rabbitTemplate.send(RabbitMqConfig.ORDER_EVENTS_EXCHANGE, routingKey, message);
    }

    private void awaitStockStatus(UUID orderId, OrderStockStatus expectedStatus) throws InterruptedException {
        for (int attempt = 0; attempt < 50; attempt++) {
            var order = orderStockUseCase.getStockOrderById(manager, orderId);
            if (order.status() == expectedStatus) {
                return;
            }
            Thread.sleep(100);
        }
        assertThat(orderStockUseCase.getStockOrderById(manager, orderId).status()).isEqualTo(expectedStatus);
    }
}
