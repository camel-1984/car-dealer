package org.example.storageservice.application.mapper;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import org.example.storageservice.application.dto.Result.CarModelResult;
import org.example.storageservice.domain.model.entity.CarModel;
import org.example.storageservice.domain.model.entity.CarPart;
import org.example.storageservice.domain.model.vo.CarPartType;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface CarModelApplicationMapper {

    @Mapping(target = "priceAmount", source = "basePrice.amount")
    @Mapping(target = "priceCurrency", source = "basePrice.currency.currencyCode")
    CarModelResult toResult(CarModel carModel);

    List<CarModelResult> toResultList(List<CarModel> carModelList);

    default Map<String, UUID> map(Map<CarPartType, CarPart> parts) {
        if (parts == null) {
            return null;
        }
        return parts.entrySet().stream().collect(Collectors.toMap(
                e -> e.getKey().part(),
                e -> e.getValue().getId()
        ));
    }

}
