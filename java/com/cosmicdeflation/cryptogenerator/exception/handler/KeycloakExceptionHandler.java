package com.cosmicdeflation.cryptogenerator.exception.handler;

import com.cosmicdeflation.cryptogenerator.exception.KeycloakUserCreationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler for Keycloak-related exceptions
 */
@RestControllerAdvice
@Slf4j
public class KeycloakExceptionHandler {

    /**
     * Handle KeycloakUserCreationException
     */
    @ExceptionHandler(KeycloakUserCreationException.class)
    public ResponseEntity<Map<String, Object>> handleKeycloakUserCreationException(KeycloakUserCreationException e) {
        log.error("Keycloak user creation error: {}", e.getMessage());

        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("timestamp", LocalDateTime.now());
        errorResponse.put("error", "User Creation Failed");
        errorResponse.put("message", e.getMessage());
        errorResponse.put("username", e.getUsername());

        if (e.getErrorCode() != null) {
            errorResponse.put("errorCode", e.getErrorCode());
        }

        // Map error codes to appropriate HTTP status codes
        HttpStatus status = determineHttpStatus(e.getErrorCode());
        errorResponse.put("status", status.value());

        return ResponseEntity.status(status).body(errorResponse);
    }


    /**
     * Determine HTTP status code based on Keycloak error code
     */
    private HttpStatus determineHttpStatus(String errorCode) {
        if (errorCode == null) {
            return HttpStatus.INTERNAL_SERVER_ERROR;
        }

        return switch (errorCode) {
            case "USER_EXISTS", "USERNAME_EXISTS", "EMAIL_EXISTS" -> HttpStatus.CONFLICT;
            case "INVALID_EMAIL", "INVALID_REQUEST" -> HttpStatus.BAD_REQUEST;
            case "UNAUTHORIZED" -> HttpStatus.UNAUTHORIZED;
            case "FORBIDDEN" -> HttpStatus.FORBIDDEN;
            case "SERVER_ERROR" -> HttpStatus.INTERNAL_SERVER_ERROR;
            case "API_ERROR" -> HttpStatus.BAD_GATEWAY;
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }
}
