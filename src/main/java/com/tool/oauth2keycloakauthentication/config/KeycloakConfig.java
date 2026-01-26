package com.tool.oauth2keycloakauthentication.config;

import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for Keycloak Admin Client.
 * Provides a bean for interacting with Keycloak Admin REST API.
 */
@Configuration
public class KeycloakConfig {

    private final KeycloakProperties keycloakProperties;

    public KeycloakConfig(KeycloakProperties keycloakProperties) {
        this.keycloakProperties = keycloakProperties;
    }

    /**
     * Creates a Keycloak admin client bean for managing users and realm resources.
     * Uses admin credentials to authenticate with Keycloak.
     *
     * @return Keycloak admin client instance
     */
    @Bean
    public Keycloak keycloakAdminClient() {
        return KeycloakBuilder.builder()
                .serverUrl(keycloakProperties.getAuthServerUrl())
                .realm("master") // Admin client authenticates against master realm
                .grantType(OAuth2Constants.PASSWORD)
                .clientId("admin-cli") // Built-in admin client
                .username(keycloakProperties.getAdminUsername())
                .password(keycloakProperties.getAdminPassword())
                .build();
    }
}
