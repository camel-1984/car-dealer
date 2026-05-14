package org.example.orderservice.application.dto.Result;

import java.util.UUID;

public record CarResult(
    UUID id,
    String brand,
    String modelName,
    Double price,
    String body,
    String fuel,
    Integer enginePower,
    Double engineVolume,
    String gearbox,
    String drive,
    String color,
    String testDriveAvailability
) {}
