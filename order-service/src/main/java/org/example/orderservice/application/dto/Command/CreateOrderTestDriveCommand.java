package org.example.orderservice.application.dto.Command;

import java.time.LocalDateTime;
import java.util.UUID;

public record CreateOrderTestDriveCommand(
        UUID carId,
        LocalDateTime testDriveDateTime
) {
}
