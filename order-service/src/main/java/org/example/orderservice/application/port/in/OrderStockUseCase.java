package org.example.orderservice.application.port.in;

import org.example.orderservice.application.dto.Command.CreateOrderStockCommand;
import org.example.orderservice.application.dto.Result.OrderStockResult;
import org.example.orderservice.domain.enums.OrderStockStatus;
import org.example.orderservice.domain.model.entity.User;

import java.util.List;
import java.util.UUID;

public interface OrderStockUseCase {

    OrderStockResult createStockOrder(User actor, CreateOrderStockCommand command);

    OrderStockResult getStockOrderById(User actor, UUID orderId);

    List<OrderStockResult> listStockOrders(User actor);

    OrderStockResult updateStockOrderStatus(User actor, UUID orderId, OrderStockStatus newStatus);

    OrderStockResult cancelStockOrder(User actor, UUID orderId);

}
