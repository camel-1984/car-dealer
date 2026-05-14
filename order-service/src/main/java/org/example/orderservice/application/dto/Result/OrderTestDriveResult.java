package org.example.orderservice.application.dto.Result;

import java.time.LocalDateTime;
import java.util.UUID;

public record OrderTestDriveResult(
        UUID id,
        UUID clientId,
        UUID carId,
        LocalDateTime testDriveDateTime
) {
}

