package com.healthdekho.exception;

/**
 * Exception thrown when a customer is ineligible for a policy.
 * Common reasons: age outside product eligibility range, all products already purchased.
 */
public class CustomerIneligibleException extends RuntimeException {

    private Long customerId;
    private String reason;

    public CustomerIneligibleException(Long customerId, String message) {
        super(message);
        this.customerId = customerId;
        this.reason = message;
    }

    public CustomerIneligibleException(Long customerId, String message, String reason) {
        super(message);
        this.customerId = customerId;
        this.reason = reason;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public String getReason() {
        return reason;
    }
}
