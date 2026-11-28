package com.healthdekho.service;

import com.healthdekho.dto.PolicySearchCriteriaRequest;
import com.healthdekho.dto.PolicySearchResponse;
import com.healthdekho.dto.PolicySearchResultRecord;
import com.healthdekho.entity.Policy;
import com.healthdekho.entity.PremiumInstallment;
import com.healthdekho.repository.PolicyRepository;
import com.healthdekho.repository.PremiumInstallmentRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for advanced policy search with multiple criteria.
 * Supports searching by policy identifier, customer name, date of birth, or combinations.
 */
@Service
@Slf4j
public class PolicySearchService {

    @Autowired
    private PolicyRepository policyRepository;

    @Autowired
    private PremiumInstallmentRepository premiumInstallmentRepository;

    /**
     * Search for policies based on multiple criteria.
     * Supports searching by policy identifier, customer name, date of birth, or combinations.
     *
     * @param request PolicySearchCriteriaRequest with search criteria and pagination
     * @return PolicySearchResponse with matching policies and pagination metadata
     */
    @Transactional(readOnly = true)
    public PolicySearchResponse searchPolicies(PolicySearchCriteriaRequest request) {
        log.info("Searching policies - identifier: {}, name: {}, dob: {}, page: {}, size: {}",
                request.policyIdentifier(), request.customerName(), request.dateOfBirth(),
                request.page(), request.pageSize());

        try {
            Pageable pageable = PageRequest.of(request.page(), request.pageSize());
            List<Policy> policies = findPoliciesByCriteria(request, pageable);

            if (policies.isEmpty()) {
                log.info("No policies found matching search criteria");
                return PolicySearchResponse.empty(request.pageSize());
            }

            // Convert to DTOs with calculated totals
            List<PolicySearchResultRecord> results = policies.stream()
                    .map(this::convertToSearchResult)
                    .collect(Collectors.toList());

            int totalCount = results.size();
            int totalPages = (int) Math.ceil((double) totalCount / request.pageSize());

            log.info("Found {} policies matching search criteria", totalCount);

            return new PolicySearchResponse(
                    results,
                    totalCount,
                    request.page(),
                    request.pageSize(),
                    totalPages,
                    "Found " + totalCount + " policies"
            );

        } catch (Exception e) {
            log.error("Error searching policies", e);
            throw new IllegalArgumentException("Policy search failed: " + e.getMessage());
        }
    }

    /**
     * Find policies based on search criteria.
     * Implements logic for single and combined search criteria.
     */
    private List<Policy> findPoliciesByCriteria(PolicySearchCriteriaRequest request, Pageable pageable) {
        // Policy identifier alone
        if (isSearchFieldPresent(request.policyIdentifier()) &&
            !isSearchFieldPresent(request.customerName()) &&
            request.dateOfBirth() == null) {
            return policyRepository.findByPolicyNumber(request.policyIdentifier())
                    .map(List::of)
                    .orElse(List.of());
        }

        // Customer name alone
        if (!isSearchFieldPresent(request.policyIdentifier()) &&
            isSearchFieldPresent(request.customerName()) &&
            request.dateOfBirth() == null) {
            return policyRepository.findByCustomer_CustomerNameContainsIgnoreCase(
                    request.customerName(), pageable);
        }

        // Date of birth alone
        if (!isSearchFieldPresent(request.policyIdentifier()) &&
            !isSearchFieldPresent(request.customerName()) &&
            request.dateOfBirth() != null) {
            return policyRepository.findByCustomer_DateOfBirth(
                    request.dateOfBirth(), pageable);
        }

        // Policy identifier + Date of birth combination
        if (isSearchFieldPresent(request.policyIdentifier()) &&
            request.dateOfBirth() != null) {
            return policyRepository.findByPolicyNumberAndCustomer_DateOfBirth(
                    request.policyIdentifier(), request.dateOfBirth())
                    .map(List::of)
                    .orElse(List.of());
        }

        // Default: empty result
        return List.of();
    }

    /**
     * Check if a search field is present and not blank.
     */
    private boolean isSearchFieldPresent(String field) {
        return field != null && !field.isBlank();
    }

    /**
     * Convert Policy entity to PolicySearchResultRecord with calculated totals.
     */
    private PolicySearchResultRecord convertToSearchResult(Policy policy) {
        // Calculate total premium paid
        BigDecimal totalPaid = calculatePolicyTotalPaid(policy);

        // Calculate remaining premium
        BigDecimal remaining = policy.getTotalPremiumPayable().subtract(totalPaid);

        // Determine payment status
        String paymentStatus = calculatePaymentStatus(policy, totalPaid);

        return new PolicySearchResultRecord(
                policy.getPolicyId(),
                policy.getPolicyNumber(),
                policy.getCustomer().getCustomerName(),
                policy.getCustomer().getDateOfBirth(),
                policy.getProduct().getPolicyName(),
                policy.getProduct().getPolicyType(),
                policy.getPolicyStartDate(),
                policy.getPolicyMaturityDate(),
                policy.getTotalPremiumPayable(),
                paymentStatus,
                totalPaid,
                remaining
        );
    }

    /**
     * Calculate total premium paid for a policy.
     */
    private BigDecimal calculatePolicyTotalPaid(Policy policy) {
        return premiumInstallmentRepository.findByPolicy_PolicyId(policy.getPolicyId()).stream()
                .map(PremiumInstallment::getAmountPaid)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Calculate overall payment status for a policy.
     * Returns PAID, PENDING, or PARTIALLY_PAID.
     */
    private String calculatePaymentStatus(Policy policy, BigDecimal totalPaid) {
        return switch (policy.getTotalPremiumPayable().compareTo(totalPaid)) {
            case 0 -> "PAID";
            default -> totalPaid.compareTo(BigDecimal.ZERO) > 0 ? "PARTIALLY_PAID" : "PENDING";
        };
    }
}
