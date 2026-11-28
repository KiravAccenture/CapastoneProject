package com.healthdekho.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * Request DTO for recording premium payments.
 * Allows paying one or more installments in a single transaction.
 * Immutable record capturing customer payment input.
 */
public record PaymentRecordingRequest(
        @NotNull(message = "Policy ID cannot be null")
        @JsonProperty("policy_id")
        Long policyId,

        @NotNull(message = "Installment payments cannot be null")
        @JsonProperty("installment_payments")
        List<InstallmentPaymentRecord> installmentPayments,

        @NotBlank(message = "Payment method cannot be blank")
        @JsonProperty("payment_method")
        String paymentMethod,

        @JsonProperty("transaction_reference")
        String transactionReference
) {
    /**
     * Compact constructor for validation.
     * Ensures installment payments list is not empty.
     */
    public PaymentRecordingRequest {
        if (installmentPayments == null || installmentPayments.isEmpty()) {
            throw new IllegalArgumentException("At least one installment payment is required");
        }
    }
}
