package com.healthdekho.exception;

/**
 * Exception thrown when attempting to record a duplicate payment.
 * Prevents duplicate payments using unique receipt number validation.
 */
public class DuplicatePaymentException extends RuntimeException {

    private String receiptNumber;

    public DuplicatePaymentException(String receiptNumber) {
        super("A payment with receipt number " + receiptNumber + " already exists");
        this.receiptNumber = receiptNumber;
    }

    public DuplicatePaymentException(String receiptNumber, String message) {
        super(message);
        this.receiptNumber = receiptNumber;
    }

    public String getReceiptNumber() {
        return receiptNumber;
    }
}
