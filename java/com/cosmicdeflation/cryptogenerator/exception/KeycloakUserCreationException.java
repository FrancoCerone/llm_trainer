package com.cosmicdeflation.cryptogenerator.exception;

/**
 * Exception thrown when user creation in Keycloak fails
 */
public class KeycloakUserCreationException extends RuntimeException {
    
    private final String username;
    private final String errorCode;
    
    public KeycloakUserCreationException(String username, String message) {
        super(message);
        this.username = username;
        this.errorCode = null;
    }
    
    public KeycloakUserCreationException(String username, String message, String errorCode) {
        super(message);
        this.username = username;
        this.errorCode = errorCode;
    }
    
    public KeycloakUserCreationException(String username, String message, Throwable cause) {
        super(message, cause);
        this.username = username;
        this.errorCode = null;
    }
    
    public KeycloakUserCreationException(String username, String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.username = username;
        this.errorCode = errorCode;
    }
    
    public String getUsername() {
        return username;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
}
