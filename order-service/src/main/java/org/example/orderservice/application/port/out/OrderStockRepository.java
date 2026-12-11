package org.example.orderservice.application.port.out;

import org.example.orderservice.domain.model.entity.OrderStock;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderStockRepository {

    void save(OrderStock order);

    Optional<OrderStock> findById(UUID id);

    Optional<OrderStock> findByIdAndClientId(UUID id, UUID clientId);

    List<OrderStock> findAll();

    List<OrderStock> findAllByClientId(UUID clientId);
}
