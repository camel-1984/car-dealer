package org.example.storageservice.application.authorization;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import org.example.storageservice.domain.exception.AuthorizationFailedException;
import org.example.storageservice.domain.exception.DomainValidationException;
import org.example.storageservice.domain.model.entity.User;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.example.storageservice.domain.enums.UserRole;
import org.springframework.stereotype.Component;

@Component
public final class Authorization {

    private final Map<UserRole, Set<Permission>> permissionsByUserRole = new EnumMap<>(Map.of(
            UserRole.USER, Set.of(
                    Permission.VIEW_CAR,
                    Permission.VIEW_CAR_LIST,
                    Permission.VIEW_CAR_LIST_WITH_FILTER,
                    Permission.VIEW_CAR_PART,
                    Permission.VIEW_CAR_PART_LIST,
                    Permission.VIEW_CAR_MODEL,
                    Permission.VIEW_CAR_MODEL_LIST,
                    Permission.VIEW_ORDER_STOCK,
                    Permission.VIEW_ORDER_CUSTOM,
                    Permission.VIEW_ORDER_TEST_DRIVE,
                    Permission.CREATE_ORDER_CUSTOM,
                    Permission.CREATE_ORDER_STOCK,
                    Permission.CREATE_ORDER_TEST_DRIVE,
                    Permission.CANCEL_ORDER_STOCK,
                    Permission.CANCEL_ORDER_CUSTOM,
                    Permission.REMOVE_TEST_DRIVE_ORDER
            ),
            UserRole.MANAGER, Set.of(
                    Permission.VIEW_CAR,
                    Permission.VIEW_CAR_LIST,
                    Permission.VIEW_CAR_LIST_WITH_FILTER,
                    Permission.VIEW_CAR_PART,
                    Permission.VIEW_CAR_PART_LIST,
                    Permission.VIEW_CAR_MODEL,
                    Permission.VIEW_CAR_MODEL_LIST,
                    Permission.VIEW_ORDER_STOCK,
                    Permission.VIEW_ORDER_CUSTOM,
                    Permission.VIEW_ORDER_TEST_DRIVE,
                    Permission.UPDATE_ORDER_STOCK_STATUS,
                    Permission.UPDATE_ORDER_CUSTOM_STATUS
            ),
            UserRole.WAREHOUSE_ADMIN, Set.of(
                    Permission.ADD_CAR,
                    Permission.EDIT_CAR,
                    Permission.VIEW_CAR,
                    Permission.VIEW_CAR_LIST,
                    Permission.VIEW_CAR_PART,
                    Permission.ADD_CAR_PART,
                    Permission.EDIT_CAR_PART,
                    Permission.VIEW_CAR_PART_LIST,
                    Permission.ADD_CAR_MODEL,
                    Permission.VIEW_CAR_MODEL,
                    Permission.VIEW_CAR_MODEL_LIST,
                    Permission.CREATE_ASSEMBLY_ORDER,
                    Permission.VIEW_ASSEMBLY_ORDER,
                    Permission.VIEW_ASSEMBLY_ORDER_LIST,
                    Permission.UPDATE_ASSEMBLY_ORDER,
                    Permission.DELETE_ASSEMBLY_ORDER,
                    Permission.UPDATE_ORDER_STOCK_STATUS,
                    Permission.UPDATE_ORDER_CUSTOM_STATUS
            ),
            UserRole.ADMIN, Set.of(
                    Permission.ADMIN_CRUD_ANY
            )
    ));

    public void require(User actor, Permission permission) {
        if (actor == null) throw new DomainValidationException("actor is null");

        if (actor.hasRole(UserRole.ADMIN)) return;

        var allowed = actor.getRole().stream()
                .map(role -> permissionsByUserRole.getOrDefault(role, Set.of()))
                .flatMap(Set::stream)
                .collect(Collectors.toSet());

        if (!allowed.contains(permission)) {
            throw new AuthorizationFailedException(
                    "Access denied: UserRole=" + actor.getRole() + ", permission=" + permission
            );
        }
    }
}
