package org.example.storageservice.domain.model.vo;

public record EngineVolume(double volume) {
    public EngineVolume {
        if (volume <= 0) {
            throw new IllegalArgumentException("Engine volume must be greater than zero");
        }
    }
}
