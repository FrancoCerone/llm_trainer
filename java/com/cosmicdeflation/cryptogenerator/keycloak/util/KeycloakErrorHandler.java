package com.cosmicdeflation.cryptogenerator.keycloak.util;

import com.cosmicdeflation.cryptogenerator.exception.KeycloakUserCreationException;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.client.HttpServerErrorException;

import java.nio.charset.StandardCharsets;

/**
 * Utility class to handle Keycloak API errors and map them to appropriate exceptions
 */
@Slf4j
public class KeycloakErrorHandler {

    /**
     * Handle Keycloak user creation errors and throw appropriate exceptions
     */
    public static void handleUserCreationError(String username, Exception e) {
        log.error("Keycloak user creation failed for username: {}", username, e);

        if (e instanceof FeignException) {
            FeignException httpError = (FeignException) e;
            int status = httpError.status();
            String responseBody = httpError.responseBody()
                    .map(bb -> StandardCharsets.UTF_8.decode(bb).toString())
                    .orElse("");

            switch (status) {
                case 409: // CONFLICT
                    throw new KeycloakUserCreationException(username,
                            "User already exists in Keycloak", "USER_EXISTS", e);

                case 400: // BAD_REQUEST
                    if (responseBody.contains("User with username") && responseBody.contains("already exists")) {
                        throw new KeycloakUserCreationException(username,
                                "Username already exists in Keycloak", "USERNAME_EXISTS", e);
                    } else if (responseBody.contains("User with email") && responseBody.contains("already exists")) {
                        throw new KeycloakUserCreationException(username,
                                "Email already exists in Keycloak", "EMAIL_EXISTS", e);
                    } else if (responseBody.contains("Invalid email")) {
                        throw new KeycloakUserCreationException(username,
                                "Invalid email format", "INVALID_EMAIL", e);
                    } else {
                        throw new KeycloakUserCreationException(username,
                                "Invalid request data: " + responseBody, "INVALID_REQUEST", e);
                    }

                case 401: // UNAUTHORIZED
                    throw new KeycloakUserCreationException(username,
                            "Unauthorized to create user in Keycloak - check admin credentials", "UNAUTHORIZED", e);

                case 403: // FORBIDDEN
                    throw new KeycloakUserCreationException(username,
                            "Forbidden to create user in Keycloak - insufficient permissions", "FORBIDDEN", e);

                default:
                    throw new KeycloakUserCreationException(username,
                            "Keycloak API error: " + status + " - " + responseBody, "API_ERROR", e);
            }

        } else if (e instanceof HttpServerErrorException serverError) {
            throw new KeycloakUserCreationException(username,
                    "Keycloak server error: " + serverError.getStatusCode() + " - " + serverError.getResponseBodyAsString(),
                    "SERVER_ERROR", e);
        } else {
            // Generic error
            throw new KeycloakUserCreationException(username,
                    "Failed to create user in Keycloak: " + e.getMessage(), "GENERIC_ERROR", e);
        }
    }


}
