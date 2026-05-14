package org.example.orderservice.domain.service;

import org.example.orderservice.domain.enums.OrderStockStatus;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public final class StockOrderStatusTransition {

    private StockOrderStatusTransition() {
    }

    private static final Map<OrderStockStatus, Set<OrderStockStatus>> transitionMap =
            new EnumMap<>(Map.of(OrderStockStatus.CREATED, EnumSet.of(OrderStockStatus.APPROVED_BY_MANAGER,
                    OrderStockStatus.CANCELLED), OrderStockStatus.APPROVED_BY_MANAGER,
                    EnumSet.of(OrderStockStatus.AWAITING_PAYMENT, OrderStockStatus.CANCELLED), OrderStockStatus.AWAITING_PAYMENT,
                    EnumSet.of(OrderStockStatus.PAID, OrderStockStatus.CANCELLED), OrderStockStatus.PAID, EnumSet.of(
                            OrderStockStatus.READY_FOR_PICKUP, OrderStockStatus.CANCELLED), OrderStockStatus.READY_FOR_PICKUP,
                    EnumSet.of(OrderStockStatus.COMPLETED, OrderStockStatus.CANCELLED),
                            OrderStockStatus.COMPLETED, EnumSet.noneOf(OrderStockStatus.class),
                            OrderStockStatus.CANCELLED, EnumSet.noneOf(OrderStockStatus.class)));

    public static boolean isValid(OrderStockStatus currentStatus, OrderStockStatus newStatus) {
        return transitionMap.getOrDefault(currentStatus, Set.of()).contains(newStatus);
    }
}

