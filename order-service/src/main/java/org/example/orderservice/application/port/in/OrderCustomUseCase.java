package org.example.orderservice.application.port.in;

import org.example.orderservice.application.dto.Command.CreateOrderCustomCommand;
import org.example.orderservice.application.dto.Result.OrderCustomResult;
import org.example.orderservice.domain.enums.OrderCustomStatus;
import org.example.orderservice.domain.model.entity.User;

import java.util.List;
import java.util.UUID;

public interface OrderCustomUseCase {

    OrderCustomResult createCustomOrder(User actor, CreateOrderCustomCommand command);

    OrderCustomResult getCustomOrderById(User actor, UUID orderId);

    List<OrderCustomResult> listCustomOrders(User actor);

    OrderCustomResult updateCustomOrderStatus(User actor, UUID orderId, OrderCustomStatus newStatus);

    OrderCustomResult cancelCustomOrder(User actor, UUID orderId);

}
