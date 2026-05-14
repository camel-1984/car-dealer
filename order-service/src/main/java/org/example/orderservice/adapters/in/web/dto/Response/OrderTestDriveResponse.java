package org.example.orderservice.adapters.in.web.dto.Response;

import java.time.LocalDateTime;
import java.util.UUID;

public record OrderTestDriveResponse (
            UUID id,
            UUID clientId,
            UUID carId,
            LocalDateTime testDriveDateTime
) {
}

