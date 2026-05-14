package org.example.orderservice.adapters.in.web.mapper;

import org.example.orderservice.adapters.in.web.dto.Request.CreateOrderStockRequest;
import org.example.orderservice.adapters.in.web.dto.Response.OrderStockResponse;
import org.example.orderservice.application.dto.Command.CreateOrderStockCommand;
import org.example.orderservice.application.dto.Result.OrderStockResult;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderStockWebMapper {

    CreateOrderStockCommand toCommand(CreateOrderStockRequest request);

    OrderStockResponse toResponse(OrderStockResult result);

    List<OrderStockResponse> toResponse(List<OrderStockResult> results);
}

