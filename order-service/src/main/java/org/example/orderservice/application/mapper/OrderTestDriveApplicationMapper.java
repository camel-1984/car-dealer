package org.example.orderservice.application.mapper;

import org.example.orderservice.application.dto.Result.OrderTestDriveResult;
import org.example.orderservice.domain.model.entity.OrderTestDrive;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderTestDriveApplicationMapper {

    @Mapping(target = "clientId", source = "client.id")
    OrderTestDriveResult toResult(OrderTestDrive order);

    List<OrderTestDriveResult> toResultList(List<OrderTestDrive> orders);
}
