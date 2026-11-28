package com.healthdekho.service;

import com.healthdekho.dto.PremiumPaymentDTO;
import com.healthdekho.entity.PremiumPayment;
import com.healthdekho.repository.PremiumPaymentRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PremiumPaymentService {

    @Autowired
    private PremiumPaymentRepository paymentRepository;

    @Transactional(readOnly = true)
    public List<PremiumPaymentDTO> getPaymentHistory(Long installmentId) {
        log.info("Fetching payment history for installment ID: {}", installmentId);

        List<PremiumPayment> payments = paymentRepository.findByInstallment_InstallmentId(installmentId);

        log.info("Found {} payments for installment ID: {}", payments.size(), installmentId);

        return payments.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private PremiumPaymentDTO convertToDTO(PremiumPayment payment) {
        return PremiumPaymentDTO.builder()
                .paymentId(payment.getPaymentId())
                .installmentId(payment.getInstallment().getInstallmentId())
                .receiptNumber(payment.getReceiptNumber())
                .paymentDate(payment.getPaymentDate())
                .premiumPaid(payment.getPremiumPaid())
                .penaltyPaid(payment.getPenaltyPaid())
                .paymentMethod(payment.getPaymentMethod())
                .transactionReference(payment.getTransactionReference())
                .build();
    }
}
