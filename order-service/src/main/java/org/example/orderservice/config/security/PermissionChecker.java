package org.example.orderservice.config.security;

import lombok.RequiredArgsConstructor;
import org.example.orderservice.application.authorization.Authorization;
import org.example.orderservice.application.authorization.Permission;
import org.example.orderservice.domain.exception.AuthorizationFailedException;
import org.example.orderservice.domain.exception.DomainValidationException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("permissionChecker")
@RequiredArgsConstructor
public class PermissionChecker {

    private final CurrentUserProvider currentUserProvider;
    private final Authorization authorization;

    public boolean hasPermission(Authentication authentication, String permissionName) {
        if (permissionName == null || permissionName.isBlank()) {
            return false;
        }

        try {
            Permission permission = Permission.valueOf(permissionName);
            authorization.require(currentUserProvider.getCurrentUser(authentication), permission);
            return true;
        } catch (IllegalArgumentException | AuthorizationFailedException | DomainValidationException ex) {
            return false;
        }
    }
}
