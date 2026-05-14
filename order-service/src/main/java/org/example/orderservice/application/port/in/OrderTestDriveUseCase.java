package org.example.orderservice.application.port.in;

import org.example.orderservice.application.dto.Command.CreateOrderTestDriveCommand;
import org.example.orderservice.application.dto.Result.OrderTestDriveResult;
import org.example.orderservice.domain.model.entity.User;

import java.util.List;
import java.util.UUID;

public interface OrderTestDriveUseCase
{
    OrderTestDriveResult createTestDriveOrder(User actor, CreateOrderTestDriveCommand command);

    OrderTestDriveResult getTestDriveOrderById(User actor, UUID orderId);

    List<OrderTestDriveResult> listTestDriveOrders(User actor);

    void cancelTestDriveOrder(User actor, UUID orderId);

}
