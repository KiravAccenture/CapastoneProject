package com.healthdekho.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

/**
 * Record representing the result of a single installment payment.
 * Returned as part of PaymentProcessingResponse.
 */
public record PaymentResultRecord(
        @JsonProperty("installment_id")
        Long installmentId,

        @JsonProperty("installment_number")
        int installmentNumber,

        @JsonProperty("receipt_number")
        String receiptNumber,

        @JsonProperty("premium_paid")
        BigDecimal premiumPaid,

        @JsonProperty("penalty_paid")
        BigDecimal penaltyPaid,

        @JsonProperty("new_payment_status")
        String newPaymentStatus,

        @JsonProperty("outstanding_amount")
        BigDecimal outstandingAmount
) {}
