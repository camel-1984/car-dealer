package org.example.orderservice.adapters.out.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "order_test_drive")
@Getter
public class OrderTestDriveJpa extends BaseJpa {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private UserJpa client;

    @Column(name = "car_id", nullable = false)
    private UUID carId;

    @Column(name = "test_drive_datetime", nullable = false)
    private LocalDateTime testDriveDateTime;

    public OrderTestDriveJpa(
            UUID id,
            UserJpa client,
            UUID carId,
            LocalDateTime testDriveDateTime
    ) {
        super(id);
        this.client = client;
        this.carId = carId;
        this.testDriveDateTime = testDriveDateTime;
    }

    protected OrderTestDriveJpa() {}
}
