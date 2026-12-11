package org.example.orderservice.application.port.out;

import org.example.orderservice.domain.model.entity.OrderTestDrive;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderTestDriveRepository {

    void save(OrderTestDrive order);

    Optional<OrderTestDrive> findById(UUID id);

    Optional<OrderTestDrive> findByIdAndClientId(UUID id, UUID clientId);

    List<OrderTestDrive> findAll();

    List<OrderTestDrive> findAllByClientId(UUID clientId);

    void deleteById(UUID id);
}
