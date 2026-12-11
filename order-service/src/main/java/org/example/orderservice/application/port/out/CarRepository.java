package org.example.orderservice.application.port.out;

import org.example.orderservice.domain.enums.TestDriveAvailability;

import java.util.Optional;
import java.util.UUID;

public interface CarRepository {

    boolean existsById(UUID id);

    Optional<TestDriveAvailability> findTestDriveAvailabilityById(UUID id);
}
