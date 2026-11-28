package com.healthdekho.service;

import com.healthdekho.dto.InsuranceClaimDTO;
import com.healthdekho.entity.InsuranceClaim;
import com.healthdekho.repository.InsuranceClaimRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class InsuranceClaimService {

    @Autowired
    private InsuranceClaimRepository claimRepository;

    @Transactional(readOnly = true)
    public List<InsuranceClaimDTO> getClaimsForCustomer(Long customerId) {
        log.info("Fetching claims for customer ID: {}", customerId);

        List<InsuranceClaim> claims = claimRepository.findByCustomer_CustomerId(customerId);

        log.info("Found {} claims for customer ID: {}", claims.size(), customerId);

        return claims.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public InsuranceClaimDTO getClaimDetails(Long claimId) {
        log.info("Fetching claim details for claim ID: {}", claimId);

        InsuranceClaim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> {
                    log.error("Claim not found with ID: {}", claimId);
                    return new RuntimeException("Claim not found");
                });

        return convertToDTO(claim);
    }

    private InsuranceClaimDTO convertToDTO(InsuranceClaim claim) {
        return InsuranceClaimDTO.builder()
                .claimId(claim.getClaimId())
                .claimNumber(claim.getClaimNumber())
                .policyId(claim.getPolicy().getPolicyId())
                .customerId(claim.getCustomer().getCustomerId())
                .claimDate(claim.getClaimDate())
                .claimAmount(claim.getClaimAmount())
                .claimDescription(claim.getClaimDescription())
                .documentsAttached(claim.getDocumentsAttached())
                .documentStatus(claim.getDocumentStatus())
                .premiumComplianceStatus(claim.getPremiumComplianceStatus())
                .aiAssessmentSummary(claim.getAiAssessmentSummary())
                .claimStatus(claim.getClaimStatus())
                .decisionReason(claim.getDecisionReason())
                .approverId(claim.getApproverId())
                .decisionTimestamp(claim.getDecisionTimestamp())
                .build();
    }
}
