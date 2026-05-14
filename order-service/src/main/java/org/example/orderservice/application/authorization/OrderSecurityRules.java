package org.example.orderservice.application.authorization;

import org.example.orderservice.domain.enums.OrderCustomStatus;
import org.example.orderservice.domain.enums.OrderStockStatus;
import org.example.orderservice.domain.enums.UserRole;
import org.example.orderservice.domain.exception.AuthorizationFailedException;
import org.example.orderservice.domain.model.entity.User;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public final class OrderSecurityRules {

    private static final Set<OrderStockStatus> MANAGER_STOCK_TARGETS = EnumSet.of(
            OrderStockStatus.APPROVED_BY_MANAGER,
            OrderStockStatus.AWAITING_PAYMENT,
            OrderStockStatus.PAID,
            OrderStockStatus.COMPLETED
    );

    private static final Set<OrderStockStatus> WAREHOUSE_STOCK_TARGETS = EnumSet.of(
            OrderStockStatus.READY_FOR_PICKUP
    );

    private static final Set<OrderCustomStatus> MANAGER_CUSTOM_TARGETS = EnumSet.of(
            OrderCustomStatus.AWAITING_PAYMENT,
            OrderCustomStatus.PAID,
            OrderCustomStatus.WAITING_DELIVERY,
            OrderCustomStatus.COMPLETED
    );

    private static final Set<OrderCustomStatus> WAREHOUSE_CUSTOM_TARGETS = EnumSet.of(
            OrderCustomStatus.APPROVED_BY_WAREHOUSE,
            OrderCustomStatus.READY_FOR_PICKUP
    );

    private OrderSecurityRules() {
    }

    public static boolean canAccessAllOrders(User actor) {
        Objects.requireNonNull(actor, "actor is null");
        return actor.hasRole(UserRole.ADMIN) || actor.hasRole(UserRole.MANAGER);
    }

    public static void requireCanCancelOwnedOrder(User actor, UUID ownerId) {
        Objects.requireNonNull(actor, "actor is null");
        Objects.requireNonNull(ownerId, "ownerId is null");

        if (actor.hasRole(UserRole.ADMIN)) {
            return;
        }
        if (actor.hasRole(UserRole.USER) && actor.getId().equals(ownerId)) {
            return;
        }

        throw new AuthorizationFailedException("Only the owner or admin can cancel this order");
    }

    public static void requireCanUpdateStockStatus(User actor, OrderStockStatus targetStatus) {
        Objects.requireNonNull(actor, "actor is null");
        Objects.requireNonNull(targetStatus, "targetStatus is null");

        if (actor.hasRole(UserRole.ADMIN)) {
            return;
        }
        if (actor.hasRole(UserRole.MANAGER) && MANAGER_STOCK_TARGETS.contains(targetStatus)) {
            return;
        }
        if (actor.hasRole(UserRole.WAREHOUSE_ADMIN) && WAREHOUSE_STOCK_TARGETS.contains(targetStatus)) {
            return;
        }

        throw new AuthorizationFailedException("Access denied for stock order status: " + targetStatus);
    }

    public static void requireCanUpdateCustomStatus(User actor, OrderCustomStatus targetStatus) {
        Objects.requireNonNull(actor, "actor is null");
        Objects.requireNonNull(targetStatus, "targetStatus is null");

        if (actor.hasRole(UserRole.ADMIN)) {
            return;
        }
        if (actor.hasRole(UserRole.MANAGER) && MANAGER_CUSTOM_TARGETS.contains(targetStatus)) {
            return;
        }
        if (actor.hasRole(UserRole.WAREHOUSE_ADMIN) && WAREHOUSE_CUSTOM_TARGETS.contains(targetStatus)) {
            return;
        }

        throw new AuthorizationFailedException("Access denied for custom order status: " + targetStatus);
    }
}
