package com.healthdekho.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PremiumInstallmentDTO {

    private Long installmentId;
    private Long policyId;
    private Integer installmentNumber;
    private LocalDate dueDate;
    private LocalDate gracePeriodEndDate;
    private BigDecimal premiumAmount;
    private BigDecimal penaltyAmount;
    private BigDecimal amountPaid;
    private String paymentStatus;
}
