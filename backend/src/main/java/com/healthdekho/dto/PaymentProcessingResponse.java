package com.healthdekho.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Response DTO for payment recording.
 * Immutable record containing payment processing results and updated policy status.
 */
public record PaymentProcessingResponse(
        @JsonProperty("policy_id")
        Long policyId,

        @JsonProperty("policy_number")
        String policyNumber,

        @JsonProperty("message")
        String message,

        @JsonProperty("total_amount_paid")
        BigDecimal totalAmountPaid,

        @JsonProperty("total_remaining_amount")
        BigDecimal totalRemainingAmount,

        @JsonProperty("payment_results")
        List<PaymentResultRecord> paymentResults,

        @JsonProperty("payment_date")
        LocalDate paymentDate
) {}
