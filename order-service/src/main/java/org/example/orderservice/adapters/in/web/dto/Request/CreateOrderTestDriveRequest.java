package org.example.orderservice.adapters.in.web.dto.Request;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public record CreateOrderTestDriveRequest (
        @NotNull UUID carId,
        @NotNull LocalDateTime testDriveDateTime
) {
}

