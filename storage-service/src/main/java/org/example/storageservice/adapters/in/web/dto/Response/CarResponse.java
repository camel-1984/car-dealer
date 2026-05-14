package org.example.storageservice.adapters.in.web.dto.Response;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import org.example.storageservice.domain.model.entity.CarModel;
import org.example.storageservice.domain.model.entity.CarPart;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

public record CarResponse (
            UUID id,
            UUID modelId,
            BigDecimal priceAmount,
            String priceCurrency,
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
