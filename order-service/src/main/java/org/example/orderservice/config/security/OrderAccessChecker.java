package org.example.orderservice.config.security;

import lombok.RequiredArgsConstructor;
import org.example.orderservice.adapters.out.persistence.repository.SpringDataOrderCustomRepository;
import org.example.orderservice.adapters.out.persistence.repository.SpringDataOrderStockRepository;
import org.example.orderservice.adapters.out.persistence.repository.SpringDataOrderTestDriveRepository;
import org.example.orderservice.domain.enums.UserRole;
import org.example.orderservice.domain.exception.AuthorizationFailedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component("orderAccessChecker")
@RequiredArgsConstructor
public class OrderAccessChecker {

    private final CurrentUserProvider currentUserProvider;
    private final SpringDataOrderCustomRepository orderCustomRepository;
    private final SpringDataOrderStockRepository orderStockRepository;
    private final SpringDataOrderTestDriveRepository orderTestDriveRepository;

    public boolean canReadCustomOrder(Authentication authentication, UUID orderId) {
        return canReadOrder(authentication, orderId, OrderType.CUSTOM);
    }

    public boolean canCancelCustomOrder(Authentication authentication, UUID orderId) {
        return canCancelOrder(authentication, orderId, OrderType.CUSTOM);
    }

    public boolean canReadStockOrder(Authentication authentication, UUID orderId) {
        return canReadOrder(authentication, orderId, OrderType.STOCK);
    }

    public boolean canCancelStockOrder(Authentication authentication, UUID orderId) {
        return canCancelOrder(authentication, orderId, OrderType.STOCK);
    }

    public boolean canReadTestDriveOrder(Authentication authentication, UUID orderId) {
        return canReadOrder(authentication, orderId, OrderType.TEST_DRIVE);
    }

    public boolean canCancelTestDriveOrder(Authentication authentication, UUID orderId) {
        return canCancelOrder(authentication, orderId, OrderType.TEST_DRIVE);
    }

    private boolean canReadOrder(Authentication authentication, UUID orderId, OrderType orderType) {
        if (orderId == null) {
            return false;
        }

        var actor = resolveActor(authentication);
        if (actor == null) {
            return false;
        }
        if (actor.hasRole(UserRole.ADMIN) || actor.hasRole(UserRole.MANAGER)) {
            return true;
        }
        if (!actor.hasRole(UserRole.USER)) {
            return false;
        }

        return switch (orderType) {
            case CUSTOM -> orderCustomRepository.existsByIdAndClientId(orderId, actor.getId());
            case STOCK -> orderStockRepository.existsByIdAndClientId(orderId, actor.getId());
            case TEST_DRIVE -> orderTestDriveRepository.existsByIdAndClientId(orderId, actor.getId());
        };
    }

    private boolean canCancelOrder(Authentication authentication, UUID orderId, OrderType orderType) {
        if (orderId == null) {
            return false;
        }

        var actor = resolveActor(authentication);
        if (actor == null) {
            return false;
        }
        if (actor.hasRole(UserRole.ADMIN)) {
            return true;
        }
        if (!actor.hasRole(UserRole.USER)) {
            return false;
        }

        return switch (orderType) {
            case CUSTOM -> orderCustomRepository.existsByIdAndClientId(orderId, actor.getId());
            case STOCK -> orderStockRepository.existsByIdAndClientId(orderId, actor.getId());
            case TEST_DRIVE -> orderTestDriveRepository.existsByIdAndClientId(orderId, actor.getId());
        };
    }

    private org.example.orderservice.domain.model.entity.User resolveActor(Authentication authentication) {
        try {
            return currentUserProvider.getCurrentUser(authentication);
        } catch (AuthorizationFailedException ex) {
            return null;
        }
    }

    private enum OrderType {
        CUSTOM,
        STOCK,
        TEST_DRIVE
    }
}
