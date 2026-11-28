package com.healthdekho.exception;

/**
 * Generic exception for policy registration failures.
 * Used for unexpected errors during policy registration that don't fit other exception categories.
 */
public class PolicyRegistrationException extends RuntimeException {

    private String errorCode;
    private Throwable cause;

    public PolicyRegistrationException(String message) {
        super(message);
        this.errorCode = "REGISTRATION_ERROR";
    }

    public PolicyRegistrationException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public PolicyRegistrationException(String message, Throwable cause, String errorCode) {
        super(message, cause);
        this.errorCode = errorCode;
        this.cause = cause;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public Throwable getUnderlyingCause() {
        return cause;
    }
}
