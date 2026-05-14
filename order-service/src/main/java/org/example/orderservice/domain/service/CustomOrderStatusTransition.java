package org.example.orderservice.domain.service;

import org.example.orderservice.domain.enums.OrderCustomStatus;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public final class CustomOrderStatusTransition {

    private CustomOrderStatusTransition() {
    }

    private static final Map<OrderCustomStatus, Set<OrderCustomStatus>> transitionMap =
            new EnumMap<>(Map.of(
                    OrderCustomStatus.CREATED, EnumSet.of(OrderCustomStatus.APPROVED_BY_WAREHOUSE, OrderCustomStatus.CANCELLED),
                    OrderCustomStatus.APPROVED_BY_WAREHOUSE, EnumSet.of(OrderCustomStatus.AWAITING_PAYMENT, OrderCustomStatus.CANCELLED),
                    OrderCustomStatus.AWAITING_PAYMENT, EnumSet.of(OrderCustomStatus.PAID, OrderCustomStatus.CANCELLED),
                    OrderCustomStatus.PAID, EnumSet.of(OrderCustomStatus.WAITING_DELIVERY, OrderCustomStatus.READY_FOR_PICKUP, OrderCustomStatus.CANCELLED),
                    OrderCustomStatus.WAITING_DELIVERY, EnumSet.of(OrderCustomStatus.READY_FOR_PICKUP, OrderCustomStatus.CANCELLED),
                    OrderCustomStatus.READY_FOR_PICKUP, EnumSet.of(OrderCustomStatus.COMPLETED, OrderCustomStatus.CANCELLED),
                    OrderCustomStatus.COMPLETED, EnumSet.noneOf(OrderCustomStatus.class),
                    OrderCustomStatus.CANCELLED, EnumSet.noneOf(OrderCustomStatus.class)
            ));

    public static boolean isValid(OrderCustomStatus currentStatus, OrderCustomStatus newStatus) {
        return transitionMap.getOrDefault(currentStatus, Set.of()).contains(newStatus);
    }

}
