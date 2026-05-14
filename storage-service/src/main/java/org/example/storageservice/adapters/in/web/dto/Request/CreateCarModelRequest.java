package org.example.storageservice.adapters.in.web.dto.Request;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

public record CreateCarModelRequest (
        @NotNull String brand,
        @NotNull String name,
        @NotNull BigDecimal priceAmount,
        @NotNull String priceCurrency,
        @NotNull Map<String, UUID> baseParts
) {
}
