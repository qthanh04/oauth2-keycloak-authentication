package com.tool.oauth2keycloakauthentication.exception;

/**
 * Exception thrown for validation errors
 * Returns HTTP 400 status
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
