package org.example.storageservice.application.dto.Filter;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import org.example.storageservice.domain.enums.Body;
import org.example.storageservice.domain.enums.Drive;
import org.example.storageservice.domain.enums.Fuel;
import org.example.storageservice.domain.enums.GearBox;
import org.example.storageservice.domain.enums.TestDriveAvailability;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

public record CarFilter (
        BigDecimal priceAmountMax,
        BigDecimal priceAmountMin,
        String priceCurrency,
        String brand,
        UUID modelId,
        Body body,
        Fuel fuel,
        Double enginePower,
        Double engineVolume,
        GearBox gearbox,
        Drive drive,
        String color,
        TestDriveAvailability testDriveAvailability,
        Map<String, UUID> parts
) {
}
