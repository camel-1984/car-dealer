package org.example.storageservice.domain.model.entity;

import lombok.Getter;
import org.example.storageservice.domain.model.vo.CarPartType;
import org.example.storageservice.domain.model.vo.Money;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Getter
public final class CarPart {

    private final UUID id;
    private CarPartType type;
    private String name;
    private Money price;
    private Set<UUID> compatibleWith;

    public static CarPart create(CarPartType type, String name, Money price, Set<UUID> compatibleWith) {
        return new CarPart(UUID.randomUUID(), type, name, price, compatibleWith);
        
    }

    public CarPart(UUID id, CarPartType type, String name, Money price, Set<UUID> compatibleWith) {
        this.id = Objects.requireNonNull(id, "id cannot be null");
        this.type = Objects.requireNonNull(type, "type cannot be null");
        validateName(name);
        this.name = name;
        this.price = Objects.requireNonNull(price, "price cannot be null");
        this.compatibleWith = copyCompatibleWith(compatibleWith);
    }

    public void changeCarPartType(CarPartType carPartType) {
        Objects.requireNonNull(carPartType, "Car part type cannot be null");
        this.type = carPartType;
    }

    public void changeName(String name) {
        validateName(name);
        this.name = name;
    }

    public void changePrice(Money price){
        Objects.requireNonNull(price, "Price cannot be null");
        this.price = price;
    }

    public void changeCompatibleWith(Set<UUID> compatibleWith){
        this.compatibleWith = copyCompatibleWith(compatibleWith);
    }

    public boolean isCompatibleWith(CarModel model) {
        Objects.requireNonNull(model, "model cannot be null");
        return compatibleWith.contains(model.getId());
    }

    public Set<UUID> getCompatibleWith() {
        return Set.copyOf(compatibleWith);
    }

    private static void validateName(String name) {
        Objects.requireNonNull(name, "name cannot be null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("name cannot be blank");
        }
    }

    private Set<UUID> copyCompatibleWith(Set<UUID> compatibleWith) {
        Objects.requireNonNull(compatibleWith, "compatibleWith cannot be null");

        Set<UUID> copied = new HashSet<>();
        for (UUID modelId : compatibleWith) {
            copied.add(Objects.requireNonNull(modelId, "null in compatibleWith"));
        }
        return copied;
    }
}
