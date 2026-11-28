package com.healthdekho.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InsuranceClaimDTO {

    private Long claimId;
    private String claimNumber;
    private Long policyId;
    private Long customerId;
    private LocalDate claimDate;
    private BigDecimal claimAmount;
    private String claimDescription;
    private Boolean documentsAttached;
    private String documentStatus;
    private String premiumComplianceStatus;
    private String aiAssessmentSummary;
    private String claimStatus;
    private String decisionReason;
    private String approverId;
    private LocalDateTime decisionTimestamp;
}
