package org.example.storageservice.adapters.in.web.dto.Request;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

public record CreateCarRequest (
        @NotNull UUID modelId,
        @NotNull BigDecimal priceAmount,
        @NotNull String priceCurrency,
        @NotNull Body body,
        @NotNull Fuel fuel,
        @NotNull Double enginePower,
        @NotNull Double engineVolume,
        @NotNull GearBox gearBox,
        @NotNull Drive drive,
        @NotNull String color,
        @NotNull TestDriveAvailability testDriveAvailability,
        @NotNull Map<String, UUID> parts
) {
}
