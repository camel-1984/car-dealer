package org.example.orderservice.adapters.in.web.mapper;

import org.example.orderservice.adapters.in.web.dto.Request.CreateOrderTestDriveRequest;
import org.example.orderservice.adapters.in.web.dto.Response.OrderTestDriveResponse;
import org.example.orderservice.application.dto.Command.CreateOrderTestDriveCommand;
import org.example.orderservice.application.dto.Result.OrderTestDriveResult;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderTestDriveWebMapper {

    CreateOrderTestDriveCommand toCommand(CreateOrderTestDriveRequest request);

    OrderTestDriveResponse toResponse(OrderTestDriveResult result);

    List<OrderTestDriveResponse> toResponse(List<OrderTestDriveResult> results);
}

