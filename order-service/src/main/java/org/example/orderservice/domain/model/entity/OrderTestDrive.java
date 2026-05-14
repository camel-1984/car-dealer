package org.example.orderservice.domain.model.entity;

import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Getter
public final class OrderTestDrive {

    private final UUID id;
    private User client;
    private UUID carId;
    private LocalDateTime testDriveDateTime;

    public static OrderTestDrive create(User client, UUID carId, LocalDateTime testDriveDateTime) {
        return new OrderTestDrive(UUID.randomUUID(), client, carId, testDriveDateTime);
    }

    public OrderTestDrive(UUID id, User client, UUID carId, LocalDateTime testDriveDateTime) {
        this.id = Objects.requireNonNull(id, "id is null");
        this.client = Objects.requireNonNull(client, "client is null");
        this.carId = Objects.requireNonNull(carId, "carId is null");
        this.testDriveDateTime = Objects.requireNonNull(testDriveDateTime, "dateTime is null");
    }

    public void changeClient(User client) {
        this.client = Objects.requireNonNull(client, "client is null");
    }

    public void changeCarId(UUID carId) {
        this.carId = Objects.requireNonNull(carId, "carId is null");
    }

    public void changeTestDriveDateTime(LocalDateTime testDriveDateTime) {
        this.testDriveDateTime = Objects.requireNonNull(testDriveDateTime, "dateTime is null");
    }
}
