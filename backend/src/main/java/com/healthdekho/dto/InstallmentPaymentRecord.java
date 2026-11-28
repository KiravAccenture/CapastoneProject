package com.healthdekho.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Record representing a single installment payment.
 * Used as part of PaymentRecordingRequest to pay one or more installments.
 */
public record InstallmentPaymentRecord(
        @NotNull(message = "Installment ID cannot be null")
        @JsonProperty("installment_id")
        Long installmentId,

        @NotNull(message = "Paid amount cannot be null")
        @DecimalMin(value = "0.01", message = "Paid amount must be greater than 0")
        @JsonProperty("paid_amount")
        BigDecimal paidAmount
) {}
