package org.example.orderservice.adapters.in.web.mapper;

import org.example.orderservice.adapters.in.web.dto.Request.CreateOrderCustomRequest;
import org.example.orderservice.adapters.in.web.dto.Response.OrderCustomResponse;
import org.example.orderservice.application.dto.Command.CreateOrderCustomCommand;
import org.example.orderservice.application.dto.Result.OrderCustomResult;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderCustomWebMapper {

    CreateOrderCustomCommand toCommand(CreateOrderCustomRequest request);

    OrderCustomResponse toResponse(OrderCustomResult result);

    List<OrderCustomResponse> toResponse(List<OrderCustomResult> results);
}

