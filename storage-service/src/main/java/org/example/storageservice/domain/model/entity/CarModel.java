package org.example.storageservice.domain.model.entity;

import lombok.Getter;
import org.example.storageservice.domain.exception.DomainValidationException;
import org.example.storageservice.domain.exception.IncompatibleComponentException;
import org.example.storageservice.domain.model.vo.CarPartType;
import org.example.storageservice.domain.model.vo.Money;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Getter
public final class CarModel {

    private final UUID id;
    private String brand;
    private String name;
    private Money basePrice;
    private Map<CarPartType, CarPart> baseParts;

    public static CarModel create(String brand, String name, Money basePrice, Map<CarPartType, CarPart> baseParts) {
        return new CarModel(UUID.randomUUID(), brand, name, basePrice, baseParts);
    }

    public CarModel(UUID id, String brand, String name, Money basePrice, Map<CarPartType, CarPart> baseParts) {
        this.id = Objects.requireNonNull(id, "Car model id cannot be null");
        validateBrand(brand);
        validateName(name);
        this.brand = brand;
        this.name = name;
        this.basePrice = Objects.requireNonNull(basePrice, "Car model base price cannot be null");
        this.baseParts = copyAndValidateBaseParts(baseParts);
    }

    public Map<CarPartType, CarPart> getBaseParts() {
        return Map.copyOf(baseParts);
    }

    public void changeBrand(String brand) {
        validateBrand(brand);
        this.brand = brand;
    }
    
    public void changeName(String name){
        validateName(name);
        this.name = name;
    }

    public void changeBasePrice(Money price) {
        Objects.requireNonNull(price, "New price cannot be null");
        this.basePrice = price;
    }

    public void changeBaseParts(Map<CarPartType, CarPart> baseParts) {
        this.baseParts = copyAndValidateBaseParts(baseParts);
    }

    private static void validateBrand(String brand) {
        Objects.requireNonNull(brand, "Car model brand cannot be null");
        if (brand.isBlank()) {
            throw new IllegalArgumentException("Car model brand cannot be blank");
        }
    }

    private static void validateName(String name) {
        Objects.requireNonNull(name, "Car model name cannot be null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Car model name cannot be blank");
        }
    }

    private Map<CarPartType, CarPart> copyAndValidateBaseParts(Map<CarPartType, CarPart> baseParts) {
        Objects.requireNonNull(baseParts, "Car model base parts cannot be null");
        if (baseParts.isEmpty()) {
            throw new DomainValidationException("Car model base parts cannot be empty");
        }

        Map<CarPartType, CarPart> copied = new HashMap<>();
        for (var entry : baseParts.entrySet()) {
            CarPartType key = Objects.requireNonNull(entry.getKey(), "key is null");
            CarPart value = Objects.requireNonNull(entry.getValue(), "value is null");

            if (!key.equals(value.getType())) {
                throw new IncompatibleComponentException("Car part type does not match map key");
            }
            copied.put(key, value);
        }
        return copied;
    }
}
