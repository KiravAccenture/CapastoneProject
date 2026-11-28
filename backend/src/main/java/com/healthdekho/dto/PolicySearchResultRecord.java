package com.healthdekho.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Record representing a single policy search result.
 * Returned as part of PolicySearchResponse.
 */
public record PolicySearchResultRecord(
        @JsonProperty("policy_id")
        Long policyId,

        @JsonProperty("policy_number")
        String policyNumber,

        @JsonProperty("customer_name")
        String customerName,

        @JsonProperty("date_of_birth")
        LocalDate dateOfBirth,

        @JsonProperty("policy_name")
        String policyName,

        @JsonProperty("policy_type")
        String policyType,

        @JsonProperty("policy_start_date")
        LocalDate policyStartDate,

        @JsonProperty("policy_maturity_date")
        LocalDate policyMaturityDate,

        @JsonProperty("total_premium_payable")
        BigDecimal totalPremiumPayable,

        @JsonProperty("premium_payment_status")
        String premiumPaymentStatus,

        @JsonProperty("total_premium_paid")
        BigDecimal totalPremiumPaid,

        @JsonProperty("remaining_premium")
        BigDecimal remainingPremium
) {}
