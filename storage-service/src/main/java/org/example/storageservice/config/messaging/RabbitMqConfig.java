package org.example.storageservice.config.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.amqp.SimpleRabbitListenerContainerFactoryConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.databind.ObjectMapper;

@Configuration
public class RabbitMqConfig {

    public static final String ORDER_EVENTS_EXCHANGE = "camel.order.events";
    public static final String ORDER_EVENTS_DEAD_LETTER_EXCHANGE = "camel.order.events.dlx";

    public static final String ORDER_SENT_FOR_APPROVAL_QUEUE = "storage.order-sent-for-approval";
    public static final String STORAGE_APPROVAL_RESULTS_QUEUE = "order.storage-approval-results";

    public static final String ORDER_SENT_FOR_APPROVAL_DLQ = ORDER_SENT_FOR_APPROVAL_QUEUE + ".dlq";
    public static final String STORAGE_APPROVAL_RESULTS_DLQ = STORAGE_APPROVAL_RESULTS_QUEUE + ".dlq";

    public static final String ORDER_SENT_FOR_APPROVAL_ROUTING_KEY = "order.sent-for-approval";
    public static final String ORDER_APPROVED_ROUTING_KEY = "order.approved";
    public static final String ORDER_REJECTED_ROUTING_KEY = "order.rejected";

    @Bean
    public TopicExchange orderEventsExchange() {
        return new TopicExchange(ORDER_EVENTS_EXCHANGE, true, false);
    }

    @Bean
    public DirectExchange orderEventsDeadLetterExchange() {
        return new DirectExchange(ORDER_EVENTS_DEAD_LETTER_EXCHANGE, true, false);
    }

    @Bean
    public Queue orderSentForApprovalQueue() {
        return QueueBuilder.durable(ORDER_SENT_FOR_APPROVAL_QUEUE)
                .deadLetterExchange(ORDER_EVENTS_DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(ORDER_SENT_FOR_APPROVAL_DLQ)
                .build();
    }

    @Bean
    public Queue storageApprovalResultsQueue() {
        return QueueBuilder.durable(STORAGE_APPROVAL_RESULTS_QUEUE)
                .deadLetterExchange(ORDER_EVENTS_DEAD_LETTER_EXCHANGE)
                .deadLetterRoutingKey(STORAGE_APPROVAL_RESULTS_DLQ)
                .build();
    }

    @Bean
    public Queue orderSentForApprovalDeadLetterQueue() {
        return QueueBuilder.durable(ORDER_SENT_FOR_APPROVAL_DLQ).build();
    }

    @Bean
    public Queue storageApprovalResultsDeadLetterQueue() {
        return QueueBuilder.durable(STORAGE_APPROVAL_RESULTS_DLQ).build();
    }

    @Bean
    public Binding orderSentForApprovalBinding(
            @Qualifier("orderSentForApprovalQueue") Queue orderSentForApprovalQueue,
            TopicExchange orderEventsExchange
    ) {
        return BindingBuilder.bind(orderSentForApprovalQueue)
                .to(orderEventsExchange)
                .with(ORDER_SENT_FOR_APPROVAL_ROUTING_KEY);
    }

    @Bean
    public Binding orderApprovedBinding(
            @Qualifier("storageApprovalResultsQueue") Queue storageApprovalResultsQueue,
            TopicExchange orderEventsExchange
    ) {
        return BindingBuilder.bind(storageApprovalResultsQueue)
                .to(orderEventsExchange)
                .with(ORDER_APPROVED_ROUTING_KEY);
    }

    @Bean
    public Binding orderRejectedBinding(
            @Qualifier("storageApprovalResultsQueue") Queue storageApprovalResultsQueue,
            TopicExchange orderEventsExchange
    ) {
        return BindingBuilder.bind(storageApprovalResultsQueue)
                .to(orderEventsExchange)
                .with(ORDER_REJECTED_ROUTING_KEY);
    }

    @Bean
    public Binding orderSentForApprovalDeadLetterBinding(
            @Qualifier("orderSentForApprovalDeadLetterQueue") Queue orderSentForApprovalDeadLetterQueue,
            DirectExchange orderEventsDeadLetterExchange
    ) {
        return BindingBuilder.bind(orderSentForApprovalDeadLetterQueue)
                .to(orderEventsDeadLetterExchange)
                .with(ORDER_SENT_FOR_APPROVAL_DLQ);
    }

    @Bean
    public Binding storageApprovalResultsDeadLetterBinding(
            @Qualifier("storageApprovalResultsDeadLetterQueue") Queue storageApprovalResultsDeadLetterQueue,
            DirectExchange orderEventsDeadLetterExchange
    ) {
        return BindingBuilder.bind(storageApprovalResultsDeadLetterQueue)
                .to(orderEventsDeadLetterExchange)
                .with(STORAGE_APPROVAL_RESULTS_DLQ);
    }

    @Bean
    public MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter jsonMessageConverter) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter);
        rabbitTemplate.setMandatory(true);
        return rabbitTemplate;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            SimpleRabbitListenerContainerFactoryConfigurer configurer,
            ConnectionFactory connectionFactory,
            MessageConverter jsonMessageConverter
    ) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        configurer.configure(factory, connectionFactory);
        factory.setMessageConverter(jsonMessageConverter);
        factory.setDefaultRequeueRejected(false);
        return factory;
    }
}
