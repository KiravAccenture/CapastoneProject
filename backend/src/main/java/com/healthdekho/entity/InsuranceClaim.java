package com.healthdekho.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "insurance_claims")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InsuranceClaim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long claimId;

    @Column(nullable = false, unique = true, length = 50)
    private String claimNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "policy_id", nullable = false)
    private Policy policy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(nullable = false)
    private LocalDate claimDate;

    @Column(nullable = false)
    private BigDecimal claimAmount;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String claimDescription;

    @Column(nullable = false)
    private Boolean documentsAttached;

    @Column(length = 30)
    private String documentStatus;

    @Column(length = 30)
    private String premiumComplianceStatus;

    @Column(columnDefinition = "TEXT")
    private String aiAssessmentSummary;

    @Column(nullable = false, length = 30)
    private String claimStatus;

    @Column(columnDefinition = "TEXT")
    private String decisionReason;

    @Column(length = 100)
    private String approverId;

    private LocalDateTime decisionTimestamp;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (claimStatus == null) claimStatus = "SUBMITTED";
        if (documentsAttached == null) documentsAttached = false;
        if (documentStatus == null) documentStatus = "PENDING";
        if (premiumComplianceStatus == null) premiumComplianceStatus = "PENDING";
    }
}
