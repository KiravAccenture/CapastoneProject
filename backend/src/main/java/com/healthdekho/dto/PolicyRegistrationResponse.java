package com.healthdekho.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Response DTO for policy registration.
 * Immutable record containing policy details after successful registration.
 */
public record PolicyRegistrationResponse(
        @JsonProperty("policy_id")
        Long policyId,

        @JsonProperty("policy_number")
        String policyNumber,

        @JsonProperty("message")
        String message,

        @JsonProperty("customer_id")
        Long customerId,

        @JsonProperty("policy_start_date")
        LocalDate policyStartDate,

        @JsonProperty("policy_maturity_date")
        LocalDate policyMaturityDate,

        @JsonProperty("total_premium_payable")
        BigDecimal totalPremiumPayable,

        @JsonProperty("total_installments")
        int totalInstallments
) {
    /**
     * Compact constructor for record validation.
     */
    public PolicyRegistrationResponse {
        // Record compact constructor for immutability
    }
}
