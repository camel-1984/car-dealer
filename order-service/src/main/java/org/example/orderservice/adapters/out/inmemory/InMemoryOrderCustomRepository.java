package org.example.orderservice.adapters.out.inmemory;

import org.example.orderservice.domain.exception.DomainValidationException;
import org.example.orderservice.domain.model.entity.OrderCustom;
import org.example.orderservice.application.port.out.OrderCustomRepository;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class InMemoryOrderCustomRepository implements OrderCustomRepository {

    private final Map<UUID, OrderCustom> storage = new HashMap<>();

    @Override
    public void save(OrderCustom order) {
        if (order == null) {
            throw new DomainValidationException("Order cannot be null");
        }
        storage.put(order.getId(), order);
    }

    @Override
    public Optional<OrderCustom> findById(UUID id) {
        Objects.requireNonNull(id, "id is null");
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Optional<OrderCustom> findByIdAndClientId(UUID id, UUID clientId) {
        return findById(id).filter(order -> order.getClient().getId().equals(clientId));
    }

    @Override
    public List<OrderCustom> findAll() {
        return storage.values().stream().toList();
    }

    @Override
    public List<OrderCustom> findAllByClientId(UUID clientId) {
        return storage.values().stream()
                .filter(order -> order.getClient().getId().equals(clientId))
                .toList();
    }
}
