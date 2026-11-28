package com.healthdekho.exception;

/**
 * Exception thrown when a customer already owns a policy for the same product.
 * Indicates duplicate policy prevention validation failure.
 */
public class DuplicatePolicyException extends RuntimeException {

    private Long customerId;
    private Long productId;
    private String reason;

    public DuplicatePolicyException(Long customerId, Long productId) {
        super("Customer already owns a policy for this product");
        this.customerId = customerId;
        this.productId = productId;
        this.reason = "One policy per product per customer is allowed";
    }

    public DuplicatePolicyException(Long customerId, Long productId, String message) {
        super(message);
        this.customerId = customerId;
        this.productId = productId;
        this.reason = message;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public Long getProductId() {
        return productId;
    }

    public String getReason() {
        return reason;
    }
}
