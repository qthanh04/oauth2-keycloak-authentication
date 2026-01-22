package com.tool.oauth2keycloakauthentication.config.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Security Auditor Aware implementation
 * Extracts current user ID from JWT token for audit trail
 */
@Slf4j
@Component
public class SecurityAuditorAware implements AuditorAware<String> {

    @Override
    public Optional<String> getCurrentAuditor() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (authentication == null || !authentication.isAuthenticated()) {
                log.debug("[SecurityAuditorAware.getCurrentAuditor] No authentication found, using SYSTEM");
                return Optional.of("SYSTEM");
            }

            // If authentication principal is anonymous
            if (authentication.getPrincipal() instanceof String) {
                String principal = (String) authentication.getPrincipal();
                if ("anonymousUser".equals(principal)) {
                    return Optional.of("SYSTEM");
                }
            }

            // Extract user ID from JWT token
            if (authentication.getPrincipal() instanceof Jwt) {
                Jwt jwt = (Jwt) authentication.getPrincipal();
                String userId = jwt.getSubject(); // Get 'sub' claim (user ID)

                log.debug("[SecurityAuditorAware.getCurrentAuditor] Current user: {}", userId);
                return Optional.of(userId);
            }

            // Fallback to username
            String username = authentication.getName();
            log.debug("[SecurityAuditorAware.getCurrentAuditor] Using username: {}", username);
            return Optional.of(username);

        } catch (Exception e) {
            log.error("[SecurityAuditorAware.getCurrentAuditor] Error getting current auditor: {}", e.getMessage());
            return Optional.of("SYSTEM");
        }
    }
}
