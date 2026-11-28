package com.healthdekho.exception;

/**
 * Exception thrown when policy dates are invalid.
 * Common reasons: policy start date in past, maturity date before start date.
 */
public class InvalidPolicyDateException extends RuntimeException {

    private String fieldName;
    private String reason;

    public InvalidPolicyDateException(String message) {
        super(message);
        this.reason = message;
    }

    public InvalidPolicyDateException(String fieldName, String message) {
        super(message);
        this.fieldName = fieldName;
        this.reason = message;
    }

    public String getFieldName() {
        return fieldName;
    }

    public String getReason() {
        return reason;
    }
}
