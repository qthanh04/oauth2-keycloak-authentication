package com.tool.oauth2keycloakauthentication.exception;

/**
 * Exception thrown when user is not authenticated
 * Returns HTTP 401 status
 */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }

    public UnauthorizedException(String message, Throwable cause) {
        super(message, cause);
    }
}
