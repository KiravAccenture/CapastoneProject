package com.healthdekho.exception;

/**
 * Exception thrown when premium payment processing fails.
 * Generic exception for payment-related business logic errors.
 */
public class PaymentProcessingException extends RuntimeException {

    private String errorCode;
    private Long installmentId;

    public PaymentProcessingException(String message) {
        super(message);
        this.errorCode = "PAYMENT_ERROR";
    }

    public PaymentProcessingException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public PaymentProcessingException(String message, String errorCode, Long installmentId) {
        super(message);
        this.errorCode = errorCode;
        this.installmentId = installmentId;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public Long getInstallmentId() {
        return installmentId;
    }
}
