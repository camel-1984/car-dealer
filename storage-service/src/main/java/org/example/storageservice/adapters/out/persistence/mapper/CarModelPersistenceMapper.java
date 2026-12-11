package org.example.storageservice.adapters.out.persistence.mapper;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import org.example.storageservice.adapters.out.persistence.entity.CarModelJpa;
import org.example.storageservice.adapters.out.persistence.entity.CarPartJpa;
import org.example.storageservice.domain.model.entity.CarModel;
import org.example.storageservice.domain.model.entity.CarPart;
import org.example.storageservice.domain.model.vo.CarPartType;
import org.example.storageservice.domain.model.vo.Money;

import java.util.Currency;
import java.util.HashMap;
import java.util.Map;

public final class CarModelPersistenceMapper {

    public static CarModelJpa toJpa(CarModel carModel) {

        Map<String, CarPartJpa> jpaMap = new HashMap<>();

        for (var j : carModel.getBaseParts().entrySet()) {
            jpaMap.put(j.getKey().part(), CarPartPersistenceMapper.toJpa(j.getValue()));
        }

        return new CarModelJpa(carModel.getId(), carModel.getBrand(),
                carModel.getName(), carModel.getBasePrice().amount(),
                carModel.getBasePrice().currency().toString(), jpaMap);
    }

    public static CarModel toDomain(CarModelJpa carModelJpa) {

        Map<CarPartType, CarPart> domainMap = new HashMap<>();

        for (var entry : carModelJpa.getBaseParts().entrySet()) {
            CarPartType type = new CarPartType(entry.getKey());
            CarPart part = CarPartPersistenceMapper.toDomain(entry.getValue());

            domainMap.put(type, part);
        }

        return new CarModel(
                carModelJpa.getId(),
                carModelJpa.getBrand(),
                carModelJpa.getName(),
                new Money(
                        carModelJpa.getPriceAmount(),
                        Currency.getInstance(carModelJpa.getPriceCurrency())
                ),
                domainMap
        );
    }
}
