package org.example.orderservice.adapters.out.inmemory;

import org.example.orderservice.domain.exception.DomainValidationException;
import org.example.orderservice.domain.model.entity.OrderTestDrive;
import org.example.orderservice.application.port.out.OrderTestDriveRepository;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class InMemoryOrderTestDriveRepository implements OrderTestDriveRepository {

    private final Map<UUID, OrderTestDrive> storage = new HashMap<>();

        @Override
        public void save(OrderTestDrive order) {
            if (order == null) {
                throw new DomainValidationException("Order cannot be null");
            }
            storage.put(order.getId(), order);
        }

        @Override
        public Optional<OrderTestDrive> findById(UUID id) {
            Objects.requireNonNull(id, "id is null" + id);
            return Optional.ofNullable(storage.get(id));
        }

        @Override
        public Optional<OrderTestDrive> findByIdAndClientId(UUID id, UUID clientId) {
            return findById(id).filter(order -> order.getClient().getId().equals(clientId));
        }

        @Override
        public List<OrderTestDrive> findAll() {
            return storage.values().stream().toList();
        }

        @Override
        public List<OrderTestDrive> findAllByClientId(UUID clientId) {
            return storage.values().stream()
                    .filter(order -> order.getClient().getId().equals(clientId))
                    .toList();
        }

        @Override
        public void deleteById(UUID id) {
            if (id == null) {
                throw new DomainValidationException("Order id cannot be null");
            }
            storage.remove(id);
        }
}
