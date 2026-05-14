package org.example.orderservice.domain.model.entity;

import lombok.Getter;
import org.example.orderservice.domain.enums.OrderCustomStatus;
import org.example.orderservice.domain.exception.DomainValidationException;
import org.example.orderservice.domain.model.vo.CarConfiguration;
import org.example.orderservice.domain.service.CustomOrderStatusTransition;

import java.util.Objects;
import java.util.UUID;

@Getter
public final class OrderCustom {

    private final UUID id;
    private User client;
    private User manager;
    private CarConfiguration configuration;
    private OrderCustomStatus status;

    public static OrderCustom create(User client, User manager, CarConfiguration configuration, OrderCustomStatus status) {
        return new OrderCustom(UUID.randomUUID(), client, manager, configuration, status);
    }

    public OrderCustom(UUID id, User client, User manager, CarConfiguration configuration, OrderCustomStatus status) {
        this.id = Objects.requireNonNull(id, "Order id cannot be null");
        this.client = Objects.requireNonNull(client, "Client cannot be null");
        this.manager = Objects.requireNonNull(manager, "Manager cannot be null");
        this.configuration = Objects.requireNonNull(configuration, "Configuration cannot be null");
        this.status = Objects.requireNonNull(status, "Order custom status cannot be null");
    }

    public void changeClient(User client) {
        Objects.requireNonNull(client, "Client cannot be null");
        this.client = client;
    }

    public void changeStatus(OrderCustomStatus status) {
        Objects.requireNonNull(status, "Status cannot be null");

        if (!CustomOrderStatusTransition.isValid(this.status, status)) {
            throw new DomainValidationException("bad status");
        }
        this.status = status;
    }

    public void changeManager(User manager) {
        Objects.requireNonNull(manager, "Manager cannot be null");
        this.manager = manager;
    }

    public void changeConfiguration(CarConfiguration configuration) {
        Objects.requireNonNull(configuration, "Configuration cannot be null");
        if (status == OrderCustomStatus.COMPLETED) {
            throw new DomainValidationException("Cannot change configuration of a completed order");
        }
        this.configuration = configuration;
    }
}
