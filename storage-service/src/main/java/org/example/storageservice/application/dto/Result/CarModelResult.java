package org.example.storageservice.application.dto.Result;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

public record CarModelResult (

    UUID id,
    String brand,
    String name,
    BigDecimal priceAmount,
    String priceCurrency,
    Map<String, UUID> baseParts
) {
}
