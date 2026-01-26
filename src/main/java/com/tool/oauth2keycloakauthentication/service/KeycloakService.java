package com.tool.oauth2keycloakauthentication.service;

import com.tool.oauth2keycloakauthentication.config.KeycloakProperties;
import com.tool.oauth2keycloakauthentication.dto.auth.LoginResponse;
import jakarta.ws.rs.core.Response;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class KeycloakService {

    private final KeycloakProperties keycloakProperties;
    private final Keycloak keycloakAdminClient;
    private final RestTemplate restTemplate = new RestTemplate();

    public LoginResponse login(String username, String password) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "password");
        body.add("client_id", keycloakProperties.getClientId());
        body.add("client_secret", keycloakProperties.getClientSecret());
        body.add("username", username);
        body.add("password", password);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<LoginResponse> response = restTemplate.exchange(
                    keycloakProperties.getTokenUri(),
                    HttpMethod.POST,
                    request,
                    LoginResponse.class);

            return response.getBody();
        } catch (Exception e) {
            log.error("Login failed for user: {}", username, e);
            throw new RuntimeException("Authentication failed: " + e.getMessage());
        }
    }

    public void logout(String refreshToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("client_id", keycloakProperties.getClientId());
        body.add("client_secret", keycloakProperties.getClientSecret());
        body.add("refresh_token", refreshToken);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

        try {
            restTemplate.exchange(
                    keycloakProperties.getLogoutUri(),
                    HttpMethod.POST,
                    request,
                    Void.class);
            log.info("Successfully logged out");
        } catch (Exception e) {
            log.error("Logout failed", e);
            throw new RuntimeException("Logout failed: " + e.getMessage());
        }
    }

    public LoginResponse refreshToken(String refreshToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "refresh_token");
        body.add("client_id", keycloakProperties.getClientId());
        body.add("client_secret", keycloakProperties.getClientSecret());
        body.add("refresh_token", refreshToken);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<LoginResponse> response = restTemplate.exchange(
                    keycloakProperties.getTokenUri(),
                    HttpMethod.POST,
                    request,
                    LoginResponse.class);

            return response.getBody();
        } catch (Exception e) {
            log.error("Token refresh failed", e);
            throw new RuntimeException("Token refresh failed: " + e.getMessage());
        }
    }

    /**
     * DTO for Keycloak user creation result
     */
    @Data
    public static class KeycloakUserCreationResult {
        private String keycloakUserId;
        private String username;
        private String generatedPassword;
        private boolean success;
        private String errorMessage;

        public static KeycloakUserCreationResult success(String keycloakUserId, String username, String password) {
            KeycloakUserCreationResult result = new KeycloakUserCreationResult();
            result.setKeycloakUserId(keycloakUserId);
            result.setUsername(username);
            result.setGeneratedPassword(password);
            result.setSuccess(true);
            return result;
        }

        public static KeycloakUserCreationResult failure(String errorMessage) {
            KeycloakUserCreationResult result = new KeycloakUserCreationResult();
            result.setSuccess(false);
            result.setErrorMessage(errorMessage);
            return result;
        }
    }

    /**
     * Creates a new student user in Keycloak with auto-generated credentials.
     * The user will be created in the student-management realm with STUDENT role.
     *
     * @param studentCode Student code for username generation (e.g., "STU2026001")
     * @param email Student email address
     * @param firstName Student first name
     * @param lastName Student last name
     * @param password Optional password. If null, will auto-generate based on student code
     * @return Result object containing Keycloak user ID and credentials
     */
    public KeycloakUserCreationResult createStudentUser(
            String studentCode,
            String email,
            String firstName,
            String lastName,
            String password) {

        try {
            // Get realm resource
            RealmResource realmResource = keycloakAdminClient.realm(keycloakProperties.getRealm());
            UsersResource usersResource = realmResource.users();

            // Generate username and password
            String username = studentCode.toLowerCase();
            String finalPassword = (password != null && !password.isEmpty())
                    ? password
                    : generateStudentPassword(studentCode);

            // Check if user already exists
            List<UserRepresentation> existingUsers = usersResource.search(username, true);
            if (!existingUsers.isEmpty()) {
                log.warn("Keycloak user already exists with username: {}", username);
                return KeycloakUserCreationResult.failure("User already exists with username: " + username);
            }

            // Create user representation
            UserRepresentation user = new UserRepresentation();
            user.setUsername(username);
            user.setEmail(email);
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setEnabled(true);
            user.setEmailVerified(false);

            // Create user in Keycloak
            Response response = usersResource.create(user);

            if (response.getStatus() == 201) {
                // Extract user ID from location header
                String locationHeader = response.getHeaderString("Location");
                String userId = locationHeader.substring(locationHeader.lastIndexOf('/') + 1);

                // Set password (temporary = true forces password change on first login)
                UserResource userResource = usersResource.get(userId);
                CredentialRepresentation credential = new CredentialRepresentation();
                credential.setType(CredentialRepresentation.PASSWORD);
                credential.setValue(finalPassword);
                credential.setTemporary(false); // Set to true if you want forced password change on first login
                userResource.resetPassword(credential);

                // Assign STUDENT role
                assignStudentRole(realmResource, userResource);

                log.info("Successfully created Keycloak user: {} with ID: {}", username, userId);
                return KeycloakUserCreationResult.success(userId, username, finalPassword);

            } else {
                String errorMsg = "Failed to create user. Status: " + response.getStatus();
                log.error(errorMsg);
                return KeycloakUserCreationResult.failure(errorMsg);
            }

        } catch (Exception e) {
            log.error("Error creating Keycloak user for student code: {}", studentCode, e);
            return KeycloakUserCreationResult.failure("Error creating user: " + e.getMessage());
        }
    }

    /**
     * Resets a student's password in Keycloak
     *
     * @param keycloakUserId Keycloak user ID
     * @param newPassword New password (if null, generates one based on username)
     * @return true if successful
     */
    public boolean resetStudentPassword(String keycloakUserId, String newPassword) {
        try {
            RealmResource realmResource = keycloakAdminClient.realm(keycloakProperties.getRealm());
            UserResource userResource = realmResource.users().get(keycloakUserId);

            CredentialRepresentation credential = new CredentialRepresentation();
            credential.setType(CredentialRepresentation.PASSWORD);
            credential.setValue(newPassword);
            credential.setTemporary(false);

            userResource.resetPassword(credential);
            log.info("Successfully reset password for Keycloak user: {}", keycloakUserId);
            return true;

        } catch (Exception e) {
            log.error("Error resetting password for Keycloak user: {}", keycloakUserId, e);
            return false;
        }
    }

    /**
     * Deletes a user from Keycloak
     *
     * @param keycloakUserId Keycloak user ID
     * @return true if successful
     */
    public boolean deleteUser(String keycloakUserId) {
        try {
            RealmResource realmResource = keycloakAdminClient.realm(keycloakProperties.getRealm());
            realmResource.users().delete(keycloakUserId);
            log.info("Successfully deleted Keycloak user: {}", keycloakUserId);
            return true;

        } catch (Exception e) {
            log.error("Error deleting Keycloak user: {}", keycloakUserId, e);
            return false;
        }
    }

    /**
     * Generates a password for student based on student code.
     * Pattern: Stu{code}@123
     * Example: STU2026001 -> StuSTU2026001@123
     */
    private String generateStudentPassword(String studentCode) {
        return "Stu" + studentCode + "@123";
    }

    /**
     * Assigns the STUDENT realm role to a user
     */
    private void assignStudentRole(RealmResource realmResource, UserResource userResource) {
        try {
            // Get the STUDENT role from realm
            var roleRepresentation = realmResource.roles().get("STUDENT").toRepresentation();

            // Assign role to user
            userResource.roles().realmLevel().add(Collections.singletonList(roleRepresentation));

            log.info("Assigned STUDENT role to user");
        } catch (Exception e) {
            log.warn("Could not assign STUDENT role - role may not exist or user already has it: {}", e.getMessage());
        }
    }
}
