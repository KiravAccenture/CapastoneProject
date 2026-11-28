package com.healthdekho.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Record representing detailed installment information.
 * Included in PolicyDetailResponse.
 */
public record InstallmentDetailRecord(
        @JsonProperty("installment_id")
        Long installmentId,

        @JsonProperty("installment_number")
        Integer installmentNumber,

        @JsonProperty("premium_amount")
        BigDecimal premiumAmount,

        @JsonProperty("due_date")
        LocalDate dueDate,

        @JsonProperty("grace_period_end_date")
        LocalDate gracePeriodEndDate,

        @JsonProperty("payment_status")
        String paymentStatus,

        @JsonProperty("amount_paid")
        BigDecimal amountPaid,

        @JsonProperty("penalty_amount")
        BigDecimal penaltyAmount,

        @JsonProperty("outstanding_amount")
        BigDecimal outstandingAmount,

        @JsonProperty("is_in_grace_period")
        Boolean isInGracePeriod
) {}
