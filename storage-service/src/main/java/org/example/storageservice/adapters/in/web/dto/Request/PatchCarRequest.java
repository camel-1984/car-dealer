package org.example.storageservice.adapters.in.web.dto.Request;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

public record PatchCarRequest (
         UUID modelId,
         BigDecimal priceAmount,
         String priceCurrency,
         Body body,
         Fuel fuel,
         Double enginePower,
         Double engineVolume,
         GearBox gearBox,
         Drive drive,
         String color,
         TestDriveAvailability testDriveAvailability,
         Map<String, UUID> parts
) {
}
