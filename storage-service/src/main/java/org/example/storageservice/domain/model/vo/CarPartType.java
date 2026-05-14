package org.example.storageservice.domain.model.vo;

import java.util.Objects;

public record CarPartType(String part) {
    public CarPartType {
        Objects.requireNonNull(part, "part is null");
        if (part.isBlank()){
            throw new IllegalArgumentException("part is blank");
        }
    }
}
