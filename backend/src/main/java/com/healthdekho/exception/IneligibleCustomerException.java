package com.healthdekho.exception;

/**
 * Exception thrown when a customer has no eligible products for recommendation.
 * This occurs when the customer already owns all available products
 * or no products match their age/eligibility criteria.
 */
public class IneligibleCustomerException extends RuntimeException {

    private final Long customerId;
    private final String reason;

    /**
     * Constructor with customer ID and reason
     *
     * @param customerId ID of the customer
     * @param reason Explanation for ineligibility
     */
    public IneligibleCustomerException(Long customerId, String reason) {
        super("Customer %d is ineligible for recommendations: %s".formatted(customerId, reason));
        this.customerId = customerId;
        this.reason = reason;
    }

    /**
     * Constructor with just message
     *
     * @param message Description of the error
     */
    public IneligibleCustomerException(String message) {
        super(message);
        this.customerId = null;
        this.reason = message;
    }

    /**
     * Get the customer ID
     *
     * @return Customer ID
     */
    public Long getCustomerId() {
        return customerId;
    }

    /**
     * Get the reason for ineligibility
     *
     * @return Reason description
     */
    public String getReason() {
        return reason;
    }
}
