package org.example.orderservice.application.port.in;

import org.example.orderservice.domain.model.entity.OrderCustom;
import org.example.orderservice.domain.model.entity.OrderStock;

public interface OutboxUseCase {

    void create(OrderCustom order);

    void create(OrderStock order);

}
