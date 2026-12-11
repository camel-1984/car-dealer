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
@Getter
@Table(name = "car_models")
public class CarModelJpa extends BaseJpa {

    @Column(name = "brand", nullable = false)
    private String brand;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "price_amount", nullable = false)
    private BigDecimal priceAmount;

    @Column(name = "price_currency", nullable = false)
    private String priceCurrency;

    @OneToMany(mappedBy = "carModel")
    @MapKey(name = "partType")
    private Map<String, CarPartJpa> baseParts = new HashMap<>();

    public CarModelJpa(UUID id, String brand, String name, BigDecimal priceAmount,
                       String priceCurrency, Map<String, CarPartJpa> baseParts){
        super(id);
        this.brand = brand;
        this.name = name;
        this.priceAmount = priceAmount;
        this.priceCurrency = priceCurrency;

        if (baseParts != null ){
            baseParts.values().forEach(this::addPart);
        }
    }

    public void addPart(CarPartJpa carPartJpa) {
        this.baseParts.put(carPartJpa.getPartType(), carPartJpa);
        carPartJpa.assignCarModel(this);
    }

    public void detachAllParts() {
        for (var i : baseParts.values()){
            i.assignCarModel(null);
        }
        baseParts.clear();
    }

    protected CarModelJpa() {}
}
