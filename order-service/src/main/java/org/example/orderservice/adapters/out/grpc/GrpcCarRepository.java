package org.example.orderservice.adapters.out.grpc;

import lombok.RequiredArgsConstructor;
import org.example.orderservice.application.port.out.CarRepository;
import org.example.orderservice.domain.enums.TestDriveAvailability;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class GrpcCarRepository implements CarRepository {

    private final InventoryGrpcClient inventoryGrpcClient;

    @Override
    public boolean existsById(UUID id) {
        return inventoryGrpcClient.getCarById(id.toString()).isPresent();
    }

    @Override
    public Optional<TestDriveAvailability> findTestDriveAvailabilityById(UUID id) {
        return inventoryGrpcClient.getCarById(id.toString())
                .map(car -> TestDriveAvailability.valueOf(car.getTestDriveAvailability()));
    }
}
