package org.example.storageservice.adapters.out.persistence.entity;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "car_parts")
@Getter
public class CarPartJpa extends BaseJpa {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_id")
    private CarJpa car;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "model_id")
    private CarModelJpa carModel;

    @Column(name = "part_type", nullable = false)
    private String partType;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "price_amount", nullable = false)
    private BigDecimal priceAmount;
    @Column(name = "price_currency", nullable = false)
    private String priceCurrency;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "car_part_compatible_with",
            joinColumns = @JoinColumn(name = "car_part_id")
    )
    @Column(name = "compatible_id", nullable = false)
    private Set<UUID> compatibleWith = new HashSet<>();

    public CarPartJpa(UUID id, String partType, String name
    , BigDecimal priceAmount, String priceCurrency, Set<UUID> compatibleWith) {
        super(id);
        this.partType = partType;
        this.name = name;
        this.priceAmount = priceAmount;
        this.priceCurrency = priceCurrency;
        if (compatibleWith != null) {
            compatibleWith.forEach(this::addCompatibleCar);
        }
    }

    public void addCompatibleCar(UUID carId){
        this.compatibleWith.add(carId);
    }

    void assignCar(CarJpa car) {
        this.car = car;
    }

    void assignCarModel(CarModelJpa carModel) {
        this.carModel = carModel;
    }

    protected CarPartJpa() {}
}
