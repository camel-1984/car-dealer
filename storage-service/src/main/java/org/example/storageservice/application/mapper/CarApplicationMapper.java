package org.example.storageservice.application.mapper;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import org.example.storageservice.application.dto.Result.CarResult;
import org.example.storageservice.domain.model.entity.Car;
import org.example.storageservice.domain.model.entity.CarPart;
import org.example.storageservice.domain.model.vo.CarPartType;
import org.example.storageservice.domain.model.vo.Color;
import org.example.storageservice.domain.model.vo.EnginePower;
import org.example.storageservice.domain.model.vo.EngineVolume;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface CarApplicationMapper {

    @Mapping(target = "modelId", source = "model.id")
    @Mapping(target = "priceAmount", source = "price.amount")
    @Mapping(target = "priceCurrency", source = "price.currency.currencyCode")
    CarResult toResult(Car car);

    List<CarResult> toResultList(List<Car> cars);

    default Map<String, UUID> map(Map<CarPartType, CarPart> parts) {
        if (parts == null) {
            return null;
        }

        return parts.entrySet().stream()
                .collect(Collectors.toMap(
                        e -> e.getKey().part(),
                        e -> e.getValue().getId()
                ));
    }

    default double map(EnginePower enginePower) {
        return enginePower.power();
    }

    default double map(EngineVolume engineVolume) {
        return engineVolume.volume();
    }

    default String map(Color color) {
        return color.name();
    }
}
