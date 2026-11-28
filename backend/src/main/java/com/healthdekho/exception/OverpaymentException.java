package com.healthdekho.exception;

import java.math.BigDecimal;

/**
 * Exception thrown when payment amount exceeds outstanding balance.
 * Prevents overpayment of installments.
 */
public class OverpaymentException extends RuntimeException {

    private Long installmentId;
    private BigDecimal paidAmount;
    private BigDecimal outstandingAmount;

    public OverpaymentException(Long installmentId, BigDecimal paidAmount, BigDecimal outstandingAmount) {
        super("Payment amount " + paidAmount + " exceeds outstanding amount " + outstandingAmount);
        this.installmentId = installmentId;
        this.paidAmount = paidAmount;
        this.outstandingAmount = outstandingAmount;
    }

    public Long getInstallmentId() {
        return installmentId;
    }

    public BigDecimal getPaidAmount() {
        return paidAmount;
    }

    public BigDecimal getOutstandingAmount() {
        return outstandingAmount;
    }
}
