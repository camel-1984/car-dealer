package org.example.orderservice.domain.model.entity;

import lombok.Getter;
import org.example.orderservice.domain.enums.OrderStockStatus;
import org.example.orderservice.domain.exception.DomainValidationException;
import org.example.orderservice.domain.service.StockOrderStatusTransition;

import java.util.Objects;
import java.util.UUID;

@Getter
public final class OrderStock {

    private final UUID id;
    private User client;
    private User manager;
    private UUID carId;
    private OrderStockStatus status;

    public static OrderStock create(User client, User manager, UUID carId, OrderStockStatus status) {
        return new OrderStock(UUID.randomUUID(), client, manager, carId, status);
    }

    public OrderStock(UUID id, User client, User manager, UUID carId, OrderStockStatus status) {
        this.id = Objects.requireNonNull(id, "Order id cannot be null");
        this.client = Objects.requireNonNull(client, "Client cannot be null");
        this.manager = Objects.requireNonNull(manager, "Manager cannot be null");
        this.carId = Objects.requireNonNull(carId, "Car id cannot be null");
        this.status = Objects.requireNonNull(status, "Order stock status cannot be null");
    }

    public void changeClient(User client) {
        Objects.requireNonNull(client, "Client cannot be null");
        this.client = client;
    }

    public void changeManager(User manager) {
        Objects.requireNonNull(manager, "New manager cannot be null");
        this.manager = manager;
    }

    public void changeCarId(UUID carId) {
        this.carId = Objects.requireNonNull(carId, "New car id cannot be null");
    }

    public void changeStatus(OrderStockStatus status) {
        Objects.requireNonNull(status, "New status cannot be null");

        if (!StockOrderStatusTransition.isValid(this.status, status)) {
            throw new DomainValidationException("bad status");
        }
        this.status = status;
    }
}
