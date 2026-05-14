package org.example.storageservice.config.security;

import org.example.storageservice.domain.enums.*;
import org.example.storageservice.domain.exception.*;
import org.example.storageservice.domain.model.entity.*;
import org.example.storageservice.domain.model.vo.*;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Component
public class KeycloakJwtRolesConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    private static final String ROLE_PREFIX = "ROLE_";

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        Set<String> roles = new LinkedHashSet<>();
        extractRealmRoles(jwt).forEach(roles::add);
        extractResourceRoles(jwt).forEach(roles::add);

        return roles.stream()
                .map(this::normalizeRole)
                .map(role -> new SimpleGrantedAuthority(ROLE_PREFIX + role))
                .map(GrantedAuthority.class::cast)
                .toList();
    }

    private Collection<String> extractRealmRoles(Jwt jwt) {
        Object claim = jwt.getClaims().get("realm_access");
        if (!(claim instanceof Map<?, ?> realmAccess)) {
            return Set.of();
        }

        Object roles = ((Map<String, Object>) realmAccess).get("roles");
        if (!(roles instanceof Collection<?> collection)) {
            return Set.of();
        }

        return collection.stream()
                .filter(String.class::isInstance)
                .map(String.class::cast)
                .toList();
    }

    private Collection<String> extractResourceRoles(Jwt jwt) {
        Object claim = jwt.getClaims().get("resource_access");
        if (!(claim instanceof Map<?, ?> resourceAccess)) {
            return Set.of();
        }

        Set<String> roles = new LinkedHashSet<>();
        for (Object clientAccess : ((Map<String, Object>) resourceAccess).values()) {
            if (!(clientAccess instanceof Map<?, ?> accessMap)) {
                continue;
            }
            Object clientRoles = ((Map<String, Object>) accessMap).get("roles");
            if (!(clientRoles instanceof Collection<?> collection)) {
                continue;
            }
            collection.stream()
                    .filter(String.class::isInstance)
                    .map(String.class::cast)
                    .forEach(roles::add);
        }

        return roles;
    }

    private String normalizeRole(String role) {
        return role.trim()
                .replace('-', '_')
                .replace(' ', '_')
                .toUpperCase(Locale.ROOT);
    }
}
