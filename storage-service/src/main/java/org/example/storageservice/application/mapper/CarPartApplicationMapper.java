package org.example.storageservice.application.mapper;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import org.example.storageservice.application.dto.Result.CarPartResult;
import org.example.storageservice.domain.model.entity.CarPart;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CarPartApplicationMapper {

    @Mapping(target = "partType", source = "type.part")
    @Mapping(target = "priceAmount", source = "price.amount")
    @Mapping(target = "priceCurrency", source = "price.currency.currencyCode")
    CarPartResult toResult(CarPart carPart);

    List<CarPartResult> toResultList(List<CarPart> carParts);
}

