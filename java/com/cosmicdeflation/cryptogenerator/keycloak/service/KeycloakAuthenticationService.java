package com.cosmicdeflation.cryptogenerator.keycloak.service;

import com.cosmicdeflation.cryptogenerator.dto.CreateUserRequest;
import com.cosmicdeflation.cryptogenerator.dto.auth.LoginRequest;
import com.cosmicdeflation.cryptogenerator.dto.auth.LoginResponse;
import com.cosmicdeflation.cryptogenerator.dto.auth.RefreshTokenRequest;
import com.cosmicdeflation.cryptogenerator.dto.auth.UserInfoResponse;
import com.cosmicdeflation.cryptogenerator.entity.User;
import com.cosmicdeflation.cryptogenerator.exception.UserNotFoundException;
import com.cosmicdeflation.cryptogenerator.factory.UserFactory;
import com.cosmicdeflation.cryptogenerator.keycloak.client.KeycloakClient;
import com.cosmicdeflation.cryptogenerator.keycloak.config.KeycloakProperties;
import com.cosmicdeflation.cryptogenerator.keycloak.dto.KeycloakCreateUserRequest;
import com.cosmicdeflation.cryptogenerator.keycloak.dto.KeycloakUserRepresentation;
import com.cosmicdeflation.cryptogenerator.keycloak.util.KeycloakErrorHandler;
import com.cosmicdeflation.cryptogenerator.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class KeycloakAuthenticationService {

    private final KeycloakClient keycloakClient;
    private final KeycloakProperties keycloakProperties;
    private final UserRepository userRepository;

    /**
     * Authenticate user using Resource Owner Password Credentials (Direct Grant)
     */
    public LoginResponse login(LoginRequest request) {
        log.info("Attempting login for user: {}", request.getUsername());

        Map<String, Object> formParams = new HashMap<>();
        formParams.put("grant_type", "password");
        formParams.put("client_id", keycloakProperties.getClientId());
        formParams.put("client_secret", keycloakProperties.getClientSecret());
        formParams.put("username", request.getUsername());
        formParams.put("password", request.getPassword());

        try {
            LoginResponse response = keycloakClient.getToken(keycloakProperties.getRealm(), formParams);
            log.info("Login successful for user: {}", request.getUsername());
            Optional<User> usernameOpt = userRepository.findByUsername(request.getUsername());
            if (usernameOpt.isPresent()) {
                User user = usernameOpt.get();
                response.setUser(UserFactory.create(user));
                return response;
            }
            log.error("the user with username :" + request.getUsername() + " found in keycloack but not in DB! Strange!");
            throw new UserNotFoundException(request.getUsername());

        } catch (Exception e) {
            log.error("Login failed for user: {}", request.getUsername(), e);
            throw new RuntimeException("Login failed: " + e.getMessage(), e);
        }
    }

    /**
     * Refresh access token using refresh token
     */
    public LoginResponse refreshToken(RefreshTokenRequest request) {
        log.info("Attempting token refresh");

        Map<String, Object> formParams = new HashMap<>();
        formParams.put("grant_type", "refresh_token");
        formParams.put("client_id", keycloakProperties.getClientId());
        formParams.put("client_secret", keycloakProperties.getClientSecret());
        formParams.put("refresh_token", request.getRefreshToken());

        try {
            LoginResponse response = keycloakClient.getToken(keycloakProperties.getRealm(), formParams);
            log.info("Token refresh successful");
            return response;
        } catch (Exception e) {
            log.error("Token refresh failed", e);
            throw new RuntimeException("Token refresh failed: " + e.getMessage(), e);
        }
    }

    /**
     * Get user info using access token
     */
    public UserInfoResponse getUserInfo(String accessToken) {
        log.info("Fetching user info");

        try {
            UserInfoResponse response = keycloakClient.getUserInfo(
                    keycloakProperties.getRealm(),
                    "Bearer " + accessToken
            );
            log.info("User info retrieved for user: {}", response.getPreferredUsername());
            return response;
        } catch (Exception e) {
            log.error("Failed to get user info", e);
            throw new RuntimeException("Failed to get user info: " + e.getMessage(), e);
        }
    }

    /**
     * Logout user by revoking tokens
     */
    public void logout(String refreshToken) {
        log.info("Attempting logout");

        Map<String, Object> formParams = new HashMap<>();
        formParams.put("client_id", keycloakProperties.getClientId());
        formParams.put("client_secret", keycloakProperties.getClientSecret());
        formParams.put("refresh_token", refreshToken);

        try {
            keycloakClient.logout(keycloakProperties.getRealm(), formParams);
            log.info("Logout successful");
        } catch (Exception e) {
            log.error("Logout failed", e);
            throw new RuntimeException("Logout failed: " + e.getMessage(), e);
        }
    }

    /**
     * Create user in Keycloak using Admin REST API
     */
    public void createUser(CreateUserRequest request) {
        log.info("Creating user in Keycloak: {}", request.getUsername());

        try {
            // Get admin token
            String adminToken = getAdminToken();

            // Create user request
            KeycloakCreateUserRequest keycloakUser = KeycloakCreateUserRequest.builder()
                    .username(request.getUsername())
                    .email(request.getEmail())
                    .firstName(request.getFirstname())
                    .lastName(request.getLastname())
                    .enabled(true)
                    .emailVerified(false)
                    .credentials(List.of(
                            KeycloakCreateUserRequest.KeycloakCredential.builder()
                                    .type("password")
                                    .value(request.getPassword())
                                    .temporary(false)
                                    .build()
                    ))
                    .build();

            keycloakClient.createUser(
                    keycloakProperties.getRealm(),
                    "Bearer " + adminToken,
                    keycloakUser
            );

            log.info("User created successfully in Keycloak: {}", request.getUsername());
        } catch (Exception e) {
            KeycloakErrorHandler.handleUserCreationError(request.getUsername(), e);
        }
    }

    /**
     * Admin logout - terminate all sessions for a user
     */
    public void adminLogoutUser(String username) {
        log.info("Admin logout for user: {}", username);

        try {
            String adminToken = getAdminToken();

            // Find user by username
            List<KeycloakUserRepresentation> users = keycloakClient.getUsers(
                    keycloakProperties.getRealm(),
                    "Bearer " + adminToken,
                    username
            );

            if (users.isEmpty()) {
                throw new RuntimeException("User not found: " + username);
            }

            String userId = users.get(0).getId();

            // Logout all sessions for the user
            keycloakClient.logoutAllSessions(
                    keycloakProperties.getRealm(),
                    userId,
                    "Bearer " + adminToken
            );

            log.info("Admin logout successful for user: {}", username);
        } catch (Exception e) {
            log.error("Admin logout failed for user: {}", username, e);
            throw new RuntimeException("Admin logout failed: " + e.getMessage(), e);
        }
    }

    /**
     * Get admin token for administrative operations
     */
    private String getAdminToken() {
        Map<String, Object> formParams = new HashMap<>();
        formParams.put("grant_type", "password");
        formParams.put("client_id", keycloakProperties.getAdmin().getClientId());
        formParams.put("client_secret", keycloakProperties.getClientSecret());
        formParams.put("username", keycloakProperties.getAdmin().getUsername());
        formParams.put("password", keycloakProperties.getAdmin().getPassword());

        try {
            LoginResponse response = keycloakClient.getAdminToken(formParams);
            return response.getAccessToken();
        } catch (Exception e) {
            log.error("Failed to get admin token", e);
            throw new RuntimeException("Failed to get admin token: " + e.getMessage(), e);
        }
    }
}
