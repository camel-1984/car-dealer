package org.example.orderservice.config.security;

import lombok.RequiredArgsConstructor;
import org.example.orderservice.application.port.out.UserRepository;
import org.example.orderservice.domain.enums.UserRole;
import org.example.orderservice.domain.exception.AuthorizationFailedException;
import org.example.orderservice.domain.model.entity.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CurrentUserProvider {

    private final UserRepository userRepository;

    public User getCurrentUser() {
        return getCurrentUser(SecurityContextHolder.getContext().getAuthentication());
    }

    public User getCurrentUser(Authentication authentication) {
        Jwt jwt = extractJwt(authentication);
        UUID userId = extractUserId(jwt);

        userRepository.findById(userId)
                .orElseThrow(() -> new AuthorizationFailedException("Authenticated user is not registered: " + userId));

        Set<UserRole> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith("ROLE_"))
                .map(authority -> authority.substring("ROLE_".length()))
                .map(this::toUserRole)
                .filter(java.util.Optional::isPresent)
                .map(java.util.Optional::get)
                .collect(java.util.stream.Collectors.toSet());

        if (roles.isEmpty()) {
            throw new AuthorizationFailedException("Authenticated user does not have any recognized role");
        }

        return new User(userId, roles);
    }

    private Jwt extractJwt(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AuthorizationFailedException("Authentication is required");
        }
        Object principal = authentication.getPrincipal();
        if (!(principal instanceof Jwt jwt)) {
            throw new AuthorizationFailedException("Unsupported authentication principal");
        }
        return jwt;
    }

    private UUID extractUserId(Jwt jwt) {
        try {
            return UUID.fromString(jwt.getSubject());
        } catch (IllegalArgumentException ex) {
            throw new AuthorizationFailedException("JWT subject must be a UUID");
        }
    }

    private java.util.Optional<UserRole> toUserRole(String roleName) {
        try {
            return java.util.Optional.of(UserRole.valueOf(roleName));
        } catch (IllegalArgumentException ex) {
            return java.util.Optional.empty();
        }
    }
}
