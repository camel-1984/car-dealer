package org.example.storageservice.adapters.out.persistence.entity;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "cars")
@Getter
public class CarJpa extends BaseJpa {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "model_id", nullable = false)
    private CarModelJpa model;

    @OneToMany(mappedBy = "car")
    @MapKey(name = "partType")
    private Map<String, CarPartJpa> parts = new HashMap<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Body body;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Fuel fuel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Drive drive;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GearBox gearbox;

    @Column(name = "price_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal priceAmount;

    @Column(name = "price_currency", nullable = false)
    private String priceCurrency;

    @Column(name = "engine_power", nullable = false)
    private double enginePower;

    @Column(name = "engine_volume", nullable = false)
    private double engineVolume;

    @Column(name = "color", nullable = false)
    private String color;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TestDriveAvailability testDriveAvailability;

    public CarJpa(
            UUID id,
            CarModelJpa model,
            Map<String, CarPartJpa> parts,
            Body body,
            Fuel fuel,
            Drive drive,
            GearBox gearbox,
            BigDecimal priceAmount,
            String priceCurrency,
            double enginePower,
            double engineVolume,
            String color,
            TestDriveAvailability testDriveAvailability
    ) {
        super(id);
        this.model = model;
        this.body = body;
        this.fuel = fuel;
        this.drive = drive;
        this.gearbox = gearbox;
        this.priceAmount = priceAmount;
        this.priceCurrency = priceCurrency;
        this.enginePower = enginePower;
        this.engineVolume = engineVolume;
        this.color = color;
        this.testDriveAvailability = testDriveAvailability;

        if (parts != null) {
            parts.values().forEach(this::addPart);
        }
    }

    public void addPart(CarPartJpa part) {
        this.parts.put(part.getPartType(), part);
        part.assignCar(this);
    }

    public void detachAllParts() {
        for (CarPartJpa part : parts.values()) {
            part.assignCar(null);
        }
        parts.clear();
    }

    protected CarJpa() {}
}
