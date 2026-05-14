package org.example.storageservice.adapters.in.web.dto.Response;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

public record CarModelResponse (
            String brand,
            String name,
            BigDecimal priceAmount,
            String priceCurrency,
            Map<String, UUID> baseParts
) {
}

