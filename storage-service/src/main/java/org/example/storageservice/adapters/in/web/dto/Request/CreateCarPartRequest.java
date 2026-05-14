package org.example.storageservice.adapters.in.web.dto.Request;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

public record CreateCarPartRequest (
        @NotBlank String partType,
        @NotBlank String name,
        @NotNull BigDecimal priceAmount,
        @NotBlank String priceCurrency,
        @NotEmpty Set<UUID> compatibleWith
) {
}

