package com.healthdekho.service;

import com.healthdekho.dto.PolicyDTO;
import com.healthdekho.entity.Policy;
import com.healthdekho.repository.PolicyRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PolicyService {

    @Autowired
    private PolicyRepository policyRepository;

    @Transactional(readOnly = true)
    public List<PolicyDTO> getCustomerPolicies(Long customerId) {
        log.info("Fetching policies for customer ID: {}", customerId);

        List<Policy> policies = policyRepository.findByCustomer_CustomerId(customerId);

        log.info("Found {} policies for customer ID: {}", policies.size(), customerId);

        return policies.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private PolicyDTO convertToDTO(Policy policy) {
        return PolicyDTO.builder()
                .policyId(policy.getPolicyId())
                .policyNumber(policy.getPolicyNumber())
                .policyName(policy.getProduct().getPolicyName())
                .policyType(policy.getProduct().getPolicyType())
                .policyTermYears(policy.getPolicyTermYears())
                .policyStartDate(policy.getPolicyStartDate())
                .policyMaturityDate(policy.getPolicyMaturityDate())
                .premiumFrequency(policy.getPremiumFrequency())
                .premiumAmount(policy.getPremiumAmount())
                .sumInsured(policy.getSumInsured())
                .totalPremiumPayable(policy.getTotalPremiumPayable())
                .policyStatus(policy.getPolicyStatus())
                .build();
    }
}
