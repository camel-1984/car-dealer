package org.example.storageservice.adapters.out.persistence.mapper;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import org.example.storageservice.adapters.out.persistence.entity.CarPartJpa;
import org.example.storageservice.domain.model.entity.CarPart;
import org.example.storageservice.domain.model.vo.CarPartType;
import org.example.storageservice.domain.model.vo.Money;

import java.util.Currency;

public final class CarPartPersistenceMapper {

    public static CarPartJpa toJpa(CarPart carPart) {
        return new CarPartJpa(carPart.getId(),
                carPart.getType().part(),
                carPart.getName(),
                carPart.getPrice().amount(),
                carPart.getPrice().currency().toString(),
                carPart.getCompatibleWith()
        );
    }

    public static CarPart toDomain(CarPartJpa carPartJpa) {
        return new CarPart(carPartJpa.getId(),
                new CarPartType(carPartJpa.getPartType()),
                carPartJpa.getName(),
                new Money(carPartJpa.getPriceAmount(),
                        Currency.getInstance(carPartJpa.getPriceCurrency())),
                        carPartJpa.getCompatibleWith());
    }
}
