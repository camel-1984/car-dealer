package org.example.orderservice.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.orderservice.application.authorization.Authorization;
import org.example.orderservice.application.dto.Command.CreateOrderCustomCommand;
import org.example.orderservice.application.event.OrderApprovedEvent;
import org.example.orderservice.application.event.OrderSentForApprovalEvent;
import org.example.orderservice.application.port.in.OrderCustomUseCase;
import org.example.orderservice.application.port.out.OutboxEventRepository;
import org.example.orderservice.application.port.out.UserRepository;
import org.example.orderservice.application.service.OutboxPublisherService;
import org.example.orderservice.config.messaging.RabbitMqConfig;
import org.example.orderservice.domain.enums.OrderCustomStatus;
import org.example.orderservice.domain.enums.OutboxEventStatus;
import org.example.orderservice.domain.enums.UserRole;
import org.example.orderservice.domain.model.entity.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.listener.RabbitListenerEndpointRegistry;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public class OrderCustomCreationIntegrationTest {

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
    private OrderCustomUseCase orderCustomUseCase;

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
    private User warehouseAdmin;

    @BeforeEach
    void setUp() {
        testUser = new User(UUID.randomUUID(), Set.of(UserRole.USER));
        manager = new User(UUID.randomUUID(), Set.of(UserRole.MANAGER));
        warehouseAdmin = new User(UUID.randomUUID(), Set.of(UserRole.WAREHOUSE_ADMIN));
        userRepository.save(testUser);
        userRepository.save(manager);
        userRepository.save(warehouseAdmin);
        Mockito.doNothing().when(authorization).require(Mockito.any(), Mockito.any());
    }

    @AfterEach
    void tearDown() {
        rabbitListenerEndpointRegistry.stop();
    }

    @Test
    void testCreateOrderCustomAndPublishEvent() throws Exception {
        UUID modelId = UUID.fromString("20000000-0000-0000-0000-000000000001");
        Map<String, UUID> selectedParts = Map.of("engine", UUID.fromString("70000000-0000-0000-0000-000000000001"));

        CreateOrderCustomCommand command = new CreateOrderCustomCommand(modelId, selectedParts);

        var result = orderCustomUseCase.createCustomOrder(testUser, command);
        assertThat(result).isNotNull();

        orderCustomUseCase.updateCustomOrderStatus(warehouseAdmin, result.id(), OrderCustomStatus.APPROVED_BY_WAREHOUSE);
        orderCustomUseCase.updateCustomOrderStatus(manager, result.id(), OrderCustomStatus.AWAITING_PAYMENT);
        var updated = orderCustomUseCase.updateCustomOrderStatus(manager, result.id(), OrderCustomStatus.PAID);
        assertThat(updated.status()).isEqualTo(OrderCustomStatus.PAID);

        outboxPublisherService.publishPendingEvents();

        Message message = rabbitTemplate.receive(RabbitMqConfig.ORDER_SENT_FOR_APPROVAL_QUEUE, 10_000);
        assertThat(message).isNotNull();
        OrderSentForApprovalEvent sentEvent = objectMapper.readValue(message.getBody(), OrderSentForApprovalEvent.class);
        assertThat(sentEvent.orderId()).isEqualTo(result.id());
        assertThat(sentEvent.modelId()).isEqualTo(modelId);
        assertThat(sentEvent.partIds()).containsExactlyInAnyOrderElementsOf(selectedParts.values());

        OrderApprovedEvent approvedEvent = OrderApprovedEvent.create(
                sentEvent.orderId(),
                sentEvent.orderType(),
                sentEvent.traceId(),
                UUID.randomUUID()
        );
        sendJson(RabbitMqConfig.ORDER_APPROVED_ROUTING_KEY, approvedEvent);

        awaitCustomStatus(result.id(), OrderCustomStatus.READY_FOR_PICKUP);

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

    private void awaitCustomStatus(UUID orderId, OrderCustomStatus expectedStatus) throws InterruptedException {
        for (int attempt = 0; attempt < 50; attempt++) {
            var order = orderCustomUseCase.getCustomOrderById(manager, orderId);
            if (order.status() == expectedStatus) {
                return;
            }
            Thread.sleep(100);
        }
        assertThat(orderCustomUseCase.getCustomOrderById(manager, orderId).status()).isEqualTo(expectedStatus);
    }
}
