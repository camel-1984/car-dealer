package org.example.storageservice.application.dto.Result;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

public record CarResult (
        UUID id,
        UUID modelId,
        BigDecimal priceAmount,
        String priceCurrency,
        Body body,
        Fuel fuel,
        double enginePower,
        double engineVolume,
        GearBox gearbox,
        Drive drive,
        String color,
        TestDriveAvailability testDriveAvailability,
        Map<String, UUID> parts
) {
}
