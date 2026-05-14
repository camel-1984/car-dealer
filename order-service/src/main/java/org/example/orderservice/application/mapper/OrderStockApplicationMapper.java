package org.example.orderservice.application.mapper;

import org.example.orderservice.application.dto.Result.OrderStockResult;
import org.example.orderservice.domain.model.entity.OrderStock;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderStockApplicationMapper {

    @Mapping(target = "clientId", source = "client.id")
    @Mapping(target = "managerId", source = "manager.id")
    OrderStockResult toResult(OrderStock orderStock);

    List<OrderStockResult> toResultList(List<OrderStock> orders);
}
