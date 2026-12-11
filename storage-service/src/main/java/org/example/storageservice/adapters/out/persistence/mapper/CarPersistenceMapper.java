package org.example.storageservice.adapters.out.persistence.mapper;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import org.example.storageservice.adapters.out.persistence.entity.CarJpa;
import org.example.storageservice.adapters.out.persistence.entity.CarModelJpa;
import org.example.storageservice.adapters.out.persistence.entity.CarPartJpa;
import org.example.storageservice.domain.model.entity.Car;
import org.example.storageservice.domain.model.entity.CarPart;

import java.util.Currency;
import java.util.HashMap;
import java.util.Map;

public final class CarPersistenceMapper {

    private CarPersistenceMapper() {
    }

    public static CarJpa toJpa(Car car, CarModelJpa modelJpa) {

        Map<String, CarPartJpa> jpaMap = new HashMap<>();

        for (var j : car.getParts().entrySet()) {
            jpaMap.put(j.getKey().part(), CarPartPersistenceMapper.toJpa(j.getValue()));
        }

        return new CarJpa(car.getId(),
                modelJpa,
                jpaMap, car.getBody(),
                car.getFuel(),
                car.getDrive(),
                car.getGearbox(),
                car.getPrice().amount(),
                car.getPrice().currency().toString(),
                car.getEnginePower().power(),
                car.getEngineVolume().volume(),
                car.getColor().name(),
                car.getTestDriveAvailability());

    }

    public static Car toDomain(CarJpa carJpa) {

        Map<CarPartType, CarPart> domainMap = new HashMap<>();

        for (var i : carJpa.getParts().entrySet()){
            domainMap.put(new CarPartType(i.getKey()),
                    CarPartPersistenceMapper.toDomain(i.getValue()));
        }


        return new Car(carJpa.getId(),
                CarModelPersistenceMapper.toDomain(carJpa.getModel()),
                new Money(carJpa.getPriceAmount(), Currency.getInstance(
                        carJpa.getPriceCurrency())),
                        carJpa.getBody(), carJpa.getFuel(),
                        new EnginePower(carJpa.getEnginePower()),
                        new EngineVolume(carJpa.getEngineVolume()),
                        carJpa.getGearbox(),
                        carJpa.getDrive(),
                        new Color(carJpa.getColor()),
                        carJpa.getTestDriveAvailability(),
                        domainMap 
                );
    }
}
