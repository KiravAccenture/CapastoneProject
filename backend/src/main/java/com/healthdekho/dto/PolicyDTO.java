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
public class PolicyDTO {

    private Long policyId;
    private String policyNumber;
    private String policyName;
    private String policyType;
    private Integer policyTerm;
    private LocalDate startDate;
    private LocalDate maturityDate;
    private String premiumFrequency;
    private BigDecimal premiumAmount;
    private BigDecimal sumInsured;
    private String status;
}
