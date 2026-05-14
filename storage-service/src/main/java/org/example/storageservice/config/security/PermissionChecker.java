package org.example.storageservice.config.security;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import lombok.RequiredArgsConstructor;
import org.example.storageservice.application.authorization.Authorization;
import org.example.storageservice.application.authorization.Permission;
import org.example.storageservice.domain.exception.AuthorizationFailedException;
import org.example.storageservice.domain.exception.DomainValidationException;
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
