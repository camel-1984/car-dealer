package org.example.storageservice.domain.model.vo;

import java.util.Objects;

public record Color(String name) {
    public Color {
        Objects.requireNonNull(name);
        if (name.isBlank()){
            throw new IllegalArgumentException("Color name cannot be blank");
        }
    }
}
