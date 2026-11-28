package com.healthdekho.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Response DTO for policy search query.
 * Immutable record containing complete policy details with installment schedule.
 */
public record PolicyDetailResponse(
        @JsonProperty("policy_id")
        Long policyId,

        @JsonProperty("policy_number")
        String policyNumber,

        @JsonProperty("customer_name")
        String customerName,

        @JsonProperty("policy_name")
        String policyName,

        @JsonProperty("policy_term_years")
        Integer policyTermYears,

        @JsonProperty("policy_start_date")
        LocalDate policyStartDate,

        @JsonProperty("policy_maturity_date")
        LocalDate policyMaturityDate,

        @JsonProperty("total_premium_payable")
        BigDecimal totalPremiumPayable,

        @JsonProperty("total_premium_paid")
        BigDecimal totalPremiumPaid,

        @JsonProperty("total_remaining_premium")
        BigDecimal totalRemainingPremium,

        @JsonProperty("policy_status")
        String policyStatus,

        @JsonProperty("installments")
        List<InstallmentDetailRecord> installments
) {}
