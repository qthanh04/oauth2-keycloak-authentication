package com.tool.oauth2keycloakauthentication.config.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security configuration for Keycloak OAuth2 Resource Server.
 * Configures JWT validation, CORS, CSRF, and endpoint security.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationConverter jwtAuthenticationConverter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Disable CSRF for stateless API
                .csrf(AbstractHttpConfigurer::disable)

                // Configure CORS
                .cors(cors -> cors.configure(http))

                // Configure session management - stateless for JWT
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Configure authorization rules FIRST (order matters!)
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints - no authentication required
                        .requestMatchers(
                                "/api/auth/**", // Auth endpoints (login, logout, refresh)
                                "/api/v1/auth/**",
                                "/api/v1/public/**",
                                "/actuator/health",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/error")
                        .permitAll()

                        // All other endpoints require authentication
                        .anyRequest().authenticated())

                // Configure OAuth2 Resource Server with JWT
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(jwtAuthenticationConverter))
                        // Don't challenge on public endpoints
                        .authenticationEntryPoint((request, response, authException) -> {
                            // For permitAll endpoints, don't send 401
                            String requestPath = request.getRequestURI();
                            if (requestPath.startsWith("/api/auth/") ||
                                    requestPath.startsWith("/api/v1/auth/") ||
                                    requestPath.startsWith("/api/v1/public/")) {
                                response.setStatus(200); // Allow through
                            } else {
                                response.sendError(401, authException.getMessage());
                            }
                        }));

        return http.build();
    }
}
