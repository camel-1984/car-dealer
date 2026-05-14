package org.example.storageservice.application.dto.Command;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

public record CreateCarPartCommand(
        String partType,
        String name,
        BigDecimal priceAmount,
        String priceCurrency,
        Set<UUID> compatibleWith
) {
}

