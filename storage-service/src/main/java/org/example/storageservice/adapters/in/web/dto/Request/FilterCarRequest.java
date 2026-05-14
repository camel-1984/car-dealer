package org.example.storageservice.adapters.in.web.dto.Request;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

public record FilterCarRequest (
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
    public boolean isEmpty() {
        return (priceAmountMin == null && priceAmountMax == null && (priceCurrency == null
        || priceCurrency.isBlank()) && (brand == null || brand.isBlank()) &&
                modelId == null && body == null && fuel == null && enginePower == null &&
                engineVolume == null && drive == null && color == null && testDriveAvailability == null &&
                parts == null);

    }
}




