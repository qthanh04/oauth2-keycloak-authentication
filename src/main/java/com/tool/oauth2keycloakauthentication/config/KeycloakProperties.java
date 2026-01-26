package com.tool.oauth2keycloakauthentication.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration properties for Keycloak integration.
 * Binds properties with prefix "keycloak" from application.properties.
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "keycloak")
public class KeycloakProperties {

    /**
     * Keycloak realm name (e.g., "student-management")
     */
    private String realm;

    /**
     * Keycloak auth server URL (e.g., "http://localhost:8080")
     */
    private String authServerUrl;

    /**
     * Keycloak client ID (e.g., "student-management-client")
     */
    private String clientId;

    /**
     * Keycloak client secret
     */
    private String clientSecret;

    /**
     * Token endpoint URI (e.g., "http://localhost:8080/realms/student-management/protocol/openid-connect/token")
     */
    private String tokenUri;

    /**
     * Logout endpoint URI (e.g., "http://localhost:8080/realms/student-management/protocol/openid-connect/logout")
     */
    private String logoutUri;

    /**
     * Userinfo endpoint URI (e.g., "http://localhost:8080/realms/student-management/protocol/openid-connect/userinfo")
     */
    private String userinfoUri;

    /**
     * Keycloak admin username for admin API access
     */
    private String adminUsername;

    /**
     * Keycloak admin password for admin API access
     */
    private String adminPassword;
}
