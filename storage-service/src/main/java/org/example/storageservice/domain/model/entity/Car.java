package org.example.storageservice.domain.model.entity;

import lombok.Getter;
import org.example.storageservice.domain.enums.Body;
import org.example.storageservice.domain.enums.Drive;
import org.example.storageservice.domain.enums.Fuel;
import org.example.storageservice.domain.enums.GearBox;
import org.example.storageservice.domain.enums.TestDriveAvailability;
import org.example.storageservice.domain.exception.IncompatibleComponentException;
import org.example.storageservice.domain.model.vo.CarPartType;
import org.example.storageservice.domain.model.vo.Color;
import org.example.storageservice.domain.model.vo.EnginePower;
import org.example.storageservice.domain.model.vo.EngineVolume;
import org.example.storageservice.domain.model.vo.Money;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Getter
public final class Car {

    private final UUID id;
    private CarModel model;
    private Money price;
    private Body body;
    private Fuel fuel;
    private EnginePower enginePower;
    private EngineVolume engineVolume;
    private GearBox gearbox;
    private Drive drive;
    private Color color;
    private TestDriveAvailability testDriveAvailability;
    private Map<CarPartType, CarPart> parts;

    public static Car create(CarModel model, Money price, Body body, Fuel fuel, EnginePower enginePower,
                             EngineVolume engineVolume, GearBox gearbox, Drive drive,
                             Color color, TestDriveAvailability testDriveAvailability, Map<CarPartType, CarPart> parts) {
        return new Car(UUID.randomUUID(), model, price, body, fuel, enginePower, engineVolume,
                gearbox, drive, color, testDriveAvailability, parts);
    }

    public Car(UUID id, CarModel model, Money price, Body body, Fuel fuel, EnginePower enginePower,
                EngineVolume engineVolume, GearBox gearbox, Drive drive,
                Color color, TestDriveAvailability testDriveAvailability, Map<CarPartType, CarPart> parts) {
        this.id = Objects.requireNonNull(id, "Car id cannot be null");
        this.model = Objects.requireNonNull(model, "Car model cannot be null");
        this.price = Objects.requireNonNull(price, "Car price cannot be null");
        this.body = Objects.requireNonNull(body, "Car body cannot be null");
        this.fuel = Objects.requireNonNull(fuel, "Car fuel cannot be null");
        this.enginePower = Objects.requireNonNull(enginePower, "Car engine power cannot be null");
        this.engineVolume = Objects.requireNonNull(engineVolume, "Car engine volume cannot be null");
        this.gearbox = Objects.requireNonNull(gearbox, "Car gearbox cannot be null");
        this.drive = Objects.requireNonNull(drive, "Car drive cannot be null");
        this.color = Objects.requireNonNull(color, "Car color cannot be null");
        this.testDriveAvailability = Objects.requireNonNull(testDriveAvailability, "Availability cannot be null");
        this.parts = copyAndValidateParts(parts, model);
    }

    public void changeModel(CarModel model) {
        CarModel newModel = Objects.requireNonNull(model, "Car model cannot be null");
        this.parts = copyAndValidateParts(parts, newModel);
        this.model = newModel;
    }

    public void changePrice(Money price) {
        this.price = Objects.requireNonNull(price, "Car price cannot be null");
    }

    public void changeBody(Body body) {
        this.body = Objects.requireNonNull(body, "Car body cannot be null");
    }

    public void changeFuel(Fuel fuel) {
        this.fuel = Objects.requireNonNull(fuel, "Car fuel cannot be null");
    }

    public void changeEnginePower(EnginePower enginePower) {
        this.enginePower = Objects.requireNonNull(enginePower, "Car engine power cannot be null");
    }

    public void changeEngineVolume(EngineVolume engineVolume) {
        this.engineVolume = Objects.requireNonNull(engineVolume, "Car engine volume cannot be null");
    }

    public void changeGearbox(GearBox gearbox) {
        this.gearbox = Objects.requireNonNull(gearbox, "Car gearbox cannot be null");
    }

    public void changeDrive(Drive drive) {
        this.drive = Objects.requireNonNull(drive, "Car drive cannot be null");
    }

    public void changeColor(Color color) {
        this.color = Objects.requireNonNull(color, "Car color cannot be null");
    }

    public void changeTestDriveAvailability(TestDriveAvailability testDriveAvailability){
        Objects.requireNonNull(testDriveAvailability, "Availability cannot be null");
        this.testDriveAvailability = testDriveAvailability;
    }

    public void changeParts(Map<CarPartType, CarPart> parts) {
        this.parts = copyAndValidateParts(parts, model);
    }

    public Map<CarPartType, CarPart> getParts() {
        return Map.copyOf(parts);
    }

    private Map<CarPartType, CarPart> copyAndValidateParts(Map<CarPartType, CarPart> parts, CarModel model) {
        Objects.requireNonNull(parts, "Car parts cannot be null");

        Map<CarPartType, CarPart> copied = new HashMap<>();
        for (var entry : parts.entrySet()) {
            CarPartType key = Objects.requireNonNull(entry.getKey(), "key is null");
            CarPart value = Objects.requireNonNull(entry.getValue(), "value is null");

            if (!key.equals(value.getType())) {
                throw new IncompatibleComponentException("Car part type does not match map key");
            }
            if (!value.isCompatibleWith(model)) {
                throw new IncompatibleComponentException("Car part is incompatible with model");
            }

            copied.put(key, value);
        }
        return copied;
    }
}
