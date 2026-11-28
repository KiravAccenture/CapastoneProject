package com.healthdekho.exception;

/**
 * Exception thrown when policy search operation fails.
 * Generic exception for search-related business logic errors.
 */
public class PolicySearchException extends RuntimeException {

    private String errorCode;

    public PolicySearchException(String message) {
        super(message);
        this.errorCode = "SEARCH_ERROR";
    }

    public PolicySearchException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
