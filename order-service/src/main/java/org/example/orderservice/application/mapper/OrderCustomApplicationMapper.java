package org.example.orderservice.application.mapper;

import org.example.orderservice.application.dto.Result.OrderCustomResult;
import org.example.orderservice.domain.model.entity.OrderCustom;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderCustomApplicationMapper {

    @Mapping(target = "clientId", source = "client.id")
    @Mapping(target = "managerId", source = "manager.id")
    @Mapping(target = "modelId", source = "configuration.modelId")
    @Mapping(target = "selectedParts", source = "configuration.selectedPartIds")
    OrderCustomResult toResult(OrderCustom orderCustom);

    List<OrderCustomResult> toResultList(List<OrderCustom> orders);
}
