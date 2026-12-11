package org.example.orderservice.adapters.out.persistence.mapper;

import org.example.orderservice.adapters.out.persistence.entity.OrderStockJpa;
import org.example.orderservice.adapters.out.persistence.entity.UserJpa;
import org.example.orderservice.domain.model.entity.OrderStock;

public final class OrderStockPersistenceMapper {

    private OrderStockPersistenceMapper() {
    }

    public static OrderStockJpa toJpa(OrderStock orderStock, UserJpa clientJpa, UserJpa managerJpa) {
        return new OrderStockJpa(
                orderStock.getId(),
                clientJpa,
                managerJpa,
                orderStock.getCarId(),
                orderStock.getStatus()
        );
    }

    public static OrderStock toDomain(OrderStockJpa orderStockJpa) {
        return new OrderStock(
                orderStockJpa.getId(),
                UserPersistenceMapper.toDomain(orderStockJpa.getClient()),
                UserPersistenceMapper.toDomain(orderStockJpa.getManager()),
                orderStockJpa.getCarId(),
                orderStockJpa.getStatus()
        );
    }
}
