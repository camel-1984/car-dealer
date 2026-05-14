package org.example.storageservice.domain.model.vo;

public record EnginePower(double power) {
    public EnginePower {
        if (power <= 0) {
            throw new IllegalArgumentException("Engine power cannot be null or blank");
        }
    }
}
