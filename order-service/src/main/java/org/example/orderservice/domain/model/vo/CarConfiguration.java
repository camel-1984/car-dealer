package org.example.orderservice.domain.model.vo;

import java.util.*;
import java.util.stream.Collectors;

public record CarConfiguration(UUID modelId, Map<String, UUID> selectedPartIds) {

    public CarConfiguration(UUID modelId, Map<String, UUID> selectedPartIds) {
        this.modelId = Objects.requireNonNull(modelId, "modelId is null");
        Objects.requireNonNull(selectedPartIds, "selectedPartIds is null");

        for (var entry : selectedPartIds.entrySet()) {
            String partType = Objects.requireNonNull(entry.getKey(), "partType is null");
            if (partType.isBlank()) {
                throw new IllegalArgumentException("partType is blank");
            }

            Objects.requireNonNull(entry.getValue(), "partId is null");
        }

        this.selectedPartIds = Map.copyOf(selectedPartIds);
    }
}
