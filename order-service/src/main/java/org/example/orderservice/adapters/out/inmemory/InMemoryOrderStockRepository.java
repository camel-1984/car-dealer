package org.example.orderservice.adapters.out.inmemory;

import org.example.orderservice.domain.exception.DomainValidationException;
import org.example.orderservice.domain.model.entity.OrderStock;
import org.example.orderservice.application.port.out.OrderStockRepository;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class InMemoryOrderStockRepository implements OrderStockRepository {

    private final Map<UUID, OrderStock> storage = new HashMap<>();

    @Override
    public void save(OrderStock order) {
        if (order == null) {
            throw new DomainValidationException("Order cannot be null");
        }
        storage.put(order.getId(), order);
    }

    @Override
    public Optional<OrderStock> findById(UUID id) {
        Objects.requireNonNull(id, "id is null" + id);
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Optional<OrderStock> findByIdAndClientId(UUID id, UUID clientId) {
        return findById(id).filter(order -> order.getClient().getId().equals(clientId));
    }

    @Override
    public List<OrderStock> findAll() {
        return storage.values().stream().toList();
    }

    @Override
    public List<OrderStock> findAllByClientId(UUID clientId) {
        return storage.values().stream()
                .filter(order -> order.getClient().getId().equals(clientId))
                .toList();
    }
}
