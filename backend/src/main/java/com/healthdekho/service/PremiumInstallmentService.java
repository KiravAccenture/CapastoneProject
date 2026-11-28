package com.healthdekho.service;

import com.healthdekho.dto.PremiumInstallmentDTO;
import com.healthdekho.entity.PremiumInstallment;
import com.healthdekho.repository.PremiumInstallmentRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PremiumInstallmentService {

    @Autowired
    private PremiumInstallmentRepository installmentRepository;

    @Transactional(readOnly = true)
    public List<PremiumInstallmentDTO> getInstallmentsForPolicy(Long policyId) {
        log.info("Fetching installments for policy ID: {}", policyId);

        List<PremiumInstallment> installments = installmentRepository.findByPolicy_PolicyId(policyId);

        log.info("Found {} installments for policy ID: {}", installments.size(), policyId);

        return installments.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private PremiumInstallmentDTO convertToDTO(PremiumInstallment installment) {
        return PremiumInstallmentDTO.builder()
                .installmentId(installment.getInstallmentId())
                .policyId(installment.getPolicy().getPolicyId())
                .installmentNumber(installment.getInstallmentNumber())
                .dueDate(installment.getDueDate())
                .gracePeriodEndDate(installment.getGracePeriodEndDate())
                .premiumAmount(installment.getPremiumAmount())
                .penaltyAmount(installment.getPenaltyAmount())
                .amountPaid(installment.getAmountPaid())
                .paymentStatus(installment.getPaymentStatus())
                .build();
    }
}
