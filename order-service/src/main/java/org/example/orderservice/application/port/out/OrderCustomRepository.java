package org.example.orderservice.application.port.out;

import org.example.orderservice.domain.model.entity.OrderCustom;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderCustomRepository {

    void save(OrderCustom order);

    Optional<OrderCustom> findById(UUID id);

    Optional<OrderCustom> findByIdAndClientId(UUID id, UUID clientId);

    List<OrderCustom> findAll();

    List<OrderCustom> findAllByClientId(UUID clientId);
}
