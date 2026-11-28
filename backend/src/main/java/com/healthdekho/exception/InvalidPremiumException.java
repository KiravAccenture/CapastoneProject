package com.healthdekho.exception;

import java.math.BigDecimal;

/**
 * Exception thrown when premium amount is invalid.
 * Common reasons: premium amount <= 0, sum insured <= 0, term <= 0.
 */
public class InvalidPremiumException extends RuntimeException {

    private String fieldName;
    private BigDecimal value;
    private String reason;

    public InvalidPremiumException(String message) {
        super(message);
        this.reason = message;
    }

    public InvalidPremiumException(String fieldName, BigDecimal value, String message) {
        super(message);
        this.fieldName = fieldName;
        this.value = value;
        this.reason = message;
    }

    public String getFieldName() {
        return fieldName;
    }

    public BigDecimal getValue() {
        return value;
    }

    public String getReason() {
        return reason;
    }
}
