package com.tool.oauth2keycloakauthentication.exception;

/**
 * Exception thrown when user doesn't have permission to access a resource
 * Returns HTTP 403 status
 */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }

    public ForbiddenException(String message, Throwable cause) {
        super(message, cause);
    }
}
