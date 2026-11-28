package com.healthdekho.service;

import com.healthdekho.dto.*;
import com.healthdekho.entity.Policy;
import com.healthdekho.entity.PremiumInstallment;
import com.healthdekho.entity.PremiumPayment;
import com.healthdekho.exception.*;
import com.healthdekho.repository.PolicyRepository;
import com.healthdekho.repository.PremiumInstallmentRepository;
import com.healthdekho.repository.PremiumPaymentRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Year;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * Service for processing premium payments and policy search.
 * Handles payment recording, validation, penalty calculation, and policy details retrieval.
 */
@Service
@Slf4j
public class PaymentProcessingService {

    @Autowired
    private PolicyRepository policyRepository;

    @Autowired
    private PremiumInstallmentRepository premiumInstallmentRepository;

    @Autowired
    private PremiumPaymentRepository premiumPaymentRepository;

    private final AtomicLong receiptCounter = new AtomicLong(0);
    private volatile boolean initialized = false;

    /**
     * Record premium payments for one or more installments.
     * Validates amounts, prevents overpayment and duplicates, updates statuses.
     *
     * @param request PaymentRecordingRequest with installment payments and policy ID
     * @return PaymentProcessingResponse with payment results and updated status
     * @throws PolicyNotFoundException if policy not found
     * @throws OverpaymentException if payment exceeds outstanding
     * @throws DuplicatePaymentException if receipt number already exists
     * @throws PaymentProcessingException for other payment errors
     */
    @Transactional
    public PaymentProcessingResponse recordPremiumPayment(PaymentRecordingRequest request) {
        log.info("Recording premium payments for policy ID: {}, payment count: {}",
                request.policyId(), request.installmentPayments().size());

        try {
            // Fetch and validate policy
            Policy policy = policyRepository.findById(request.policyId())
                    .orElseThrow(() -> new PolicyNotFoundException(request.policyId()));

            List<PaymentResultRecord> paymentResults = new ArrayList<>();
            BigDecimal totalPaid = BigDecimal.ZERO;

            // Process each installment payment
            for (InstallmentPaymentRecord paymentRecord : request.installmentPayments()) {
                PaymentResultRecord result = processInstallmentPayment(
                        policy,
                        paymentRecord,
                        request.paymentMethod(),
                        request.transactionReference()
                );
                paymentResults.add(result);
                totalPaid = totalPaid.add(paymentRecord.paidAmount());
            }

            // Calculate policy totals
            BigDecimal policyTotalPaid = calculatePolicyTotalPaid(policy);
            BigDecimal totalRemaining = policy.getTotalPremiumPayable().subtract(policyTotalPaid);

            // Check if policy is fully paid
            checkPolicyFullyPaid(policy);

            log.info("Successfully recorded payments for policy {}: total paid = {}",
                    policy.getPolicyNumber(), totalPaid);

            return new PaymentProcessingResponse(
                    policy.getPolicyId(),
                    policy.getPolicyNumber(),
                    "Payments recorded successfully",
                    totalPaid,
                    totalRemaining,
                    paymentResults,
                    LocalDate.now()
            );

        } catch (PolicyNotFoundException | OverpaymentException | DuplicatePaymentException |
                 PaymentProcessingException e) {
            log.warn("Payment processing failed: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error processing payments", e);
            throw new PaymentProcessingException(
                    "Failed to process payments: " + e.getMessage(),
                    "PAYMENT_FAILED"
            );
        }
    }

    /**
     * Process a single installment payment.
     * Validates, creates payment record, updates installment status.
     */
    private PaymentResultRecord processInstallmentPayment(
            Policy policy,
            InstallmentPaymentRecord paymentRecord,
            String paymentMethod,
            String transactionReference) {

        // Fetch installment
        PremiumInstallment installment = premiumInstallmentRepository.findById(paymentRecord.installmentId())
                .orElseThrow(() -> new PaymentProcessingException(
                        "Installment not found with ID: " + paymentRecord.installmentId(),
                        "INSTALLMENT_NOT_FOUND",
                        paymentRecord.installmentId()
                ));

        // Validate payment amount
        validatePaymentAmount(installment, paymentRecord.paidAmount());

        // Check for duplicate receipt
        String receiptNumber = generateReceiptNumber();
        checkDuplicateReceipt(receiptNumber);

        // Calculate penalty if applicable
        BigDecimal penaltyPaid = BigDecimal.ZERO;
        if (isGracePeriodExpired(installment)) {
            penaltyPaid = calculateAndApplyPenalty(installment);
        }

        // Create payment record
        PremiumPayment payment = new PremiumPayment();
        payment.setInstallment(installment);
        payment.setReceiptNumber(receiptNumber);
        payment.setPaymentDate(LocalDate.now());
        payment.setPremiumPaid(paymentRecord.paidAmount());
        payment.setPenaltyPaid(penaltyPaid);
        payment.setPaymentMethod(paymentMethod);
        payment.setTransactionReference(transactionReference);

        premiumPaymentRepository.save(payment);

        // Update installment
        installment.setAmountPaid(installment.getAmountPaid().add(paymentRecord.paidAmount()));
        updateInstallmentStatus(installment);
        premiumInstallmentRepository.save(installment);

        log.debug("Processed payment for installment {}: receipt={}, amount={}",
                installment.getInstallmentId(), receiptNumber, paymentRecord.paidAmount());

        // Calculate outstanding amount
        BigDecimal totalDue = installment.getPremiumAmount().add(installment.getPenaltyAmount());
        BigDecimal outstanding = totalDue.subtract(installment.getAmountPaid());

        return new PaymentResultRecord(
                installment.getInstallmentId(),
                installment.getInstallmentNumber(),
                receiptNumber,
                paymentRecord.paidAmount(),
                penaltyPaid,
                installment.getPaymentStatus(),
                outstanding
        );
    }

    /**
     * Search for policy by policy number and retrieve its details.
     *
     * @param request PolicySearchRequest with policyIdentifier
     * @return PolicyDetailResponse with installment schedule
     * @throws PolicyNotFoundException if policy not found
     */
    @Transactional(readOnly = true)
    public PolicyDetailResponse searchPolicy(PolicySearchRequest request) {
        log.info("Searching for policy: {}", request.policyIdentifier());

        Policy policy = policyRepository.findByPolicyNumber(request.policyIdentifier())
                .orElseThrow(() -> new PolicyNotFoundException(request.policyIdentifier(), true));

        // Fetch all installments
        List<PremiumInstallment> installments = premiumInstallmentRepository
                .findByPolicy_PolicyId(policy.getPolicyId());

        // Calculate totals
        BigDecimal totalPaid = calculatePolicyTotalPaid(policy);
        BigDecimal totalRemaining = policy.getTotalPremiumPayable().subtract(totalPaid);

        // Convert to DTOs
        List<InstallmentDetailRecord> installmentDetails = installments.stream()
                .map(this::convertToInstallmentDetail)
                .collect(Collectors.toList());

        log.info("Found policy {} with {} installments", policy.getPolicyNumber(), installments.size());

        return new PolicyDetailResponse(
                policy.getPolicyId(),
                policy.getPolicyNumber(),
                policy.getCustomer().getCustomerName(),
                policy.getProduct().getPolicyName(),
                policy.getProduct().getPolicyTermYears(),
                policy.getPolicyStartDate(),
                policy.getPolicyMaturityDate(),
                policy.getTotalPremiumPayable(),
                totalPaid,
                totalRemaining,
                policy.getPolicyStatus(),
                installmentDetails
        );
    }

    /**
     * Get payment history for a specific installment.
     */
    @Transactional(readOnly = true)
    public List<PremiumPaymentDTO> getPaymentHistory(Long installmentId) {
        log.debug("Fetching payment history for installment ID: {}", installmentId);

        PremiumInstallment installment = premiumInstallmentRepository.findById(installmentId)
                .orElseThrow(() -> new PaymentProcessingException(
                        "Installment not found with ID: " + installmentId,
                        "INSTALLMENT_NOT_FOUND",
                        installmentId
                ));

        return premiumPaymentRepository.findByInstallment(installment).stream()
                .sorted(Comparator.comparing(PremiumPayment::getPaymentDate))
                .map(this::convertToPaymentDTO)
                .collect(Collectors.toList());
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
     * Validate payment amount doesn't exceed outstanding.
     */
    private void validatePaymentAmount(PremiumInstallment installment, BigDecimal amount) {
        BigDecimal totalDue = installment.getPremiumAmount().add(installment.getPenaltyAmount());
        BigDecimal outstanding = totalDue.subtract(installment.getAmountPaid());

        if (amount.compareTo(outstanding) > 0) {
            throw new OverpaymentException(
                    installment.getInstallmentId(),
                    amount,
                    outstanding
            );
        }
    }

    /**
     * Check if receipt number already exists.
     */
    private void checkDuplicateReceipt(String receiptNumber) {
        if (premiumPaymentRepository.findByReceiptNumber(receiptNumber).isPresent()) {
            throw new DuplicatePaymentException(receiptNumber);
        }
    }

    /**
     * Generate unique receipt number in RCP-YYYY-NNNNNN format.
     */
    private String generateReceiptNumber() {
        if (!initialized) {
            synchronized (this) {
                if (!initialized) {
                    initializeReceiptCounter();
                    initialized = true;
                }
            }
        }

        long nextSequence = receiptCounter.incrementAndGet();
        String currentYear = String.valueOf(Year.now().getValue());
        String sequentialNumber = String.format("%06d", nextSequence);

        return "RCP-" + currentYear + "-" + sequentialNumber;
    }

    /**
     * Initialize receipt counter from database.
     */
    private void initializeReceiptCounter() {
        try {
            long currentYear = Year.now().getValue();
            String yearPrefix = "RCP-" + currentYear + "-";

            long receiptCount = premiumPaymentRepository.findAll().stream()
                    .filter(p -> p.getReceiptNumber() != null && p.getReceiptNumber().startsWith(yearPrefix))
                    .count();

            receiptCounter.set(receiptCount);
            log.info("Receipt counter initialized to: {}", receiptCount);
        } catch (Exception e) {
            log.warn("Failed to initialize receipt counter, starting from 0", e);
            receiptCounter.set(0);
        }
    }

    /**
     * Check if grace period has expired.
     */
    private boolean isGracePeriodExpired(PremiumInstallment installment) {
        return LocalDate.now().isAfter(installment.getGracePeriodEndDate());
    }

    /**
     * Calculate and apply 10% penalty.
     */
    private BigDecimal calculateAndApplyPenalty(PremiumInstallment installment) {
        // Only apply penalty once
        if (installment.getPenaltyAmount().compareTo(BigDecimal.ZERO) > 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal outstanding = installment.getPremiumAmount().subtract(installment.getAmountPaid());
        BigDecimal penalty = outstanding.multiply(new BigDecimal("0.10"));

        installment.setPenaltyAmount(penalty);
        installment.setPaymentStatus("OVERDUE");

        log.debug("Applied 10% penalty to installment {}: {} (from outstanding {})",
                installment.getInstallmentId(), penalty, outstanding);

        return penalty;
    }

    /**
     * Update installment payment status based on amount paid.
     */
    private void updateInstallmentStatus(PremiumInstallment installment) {
        BigDecimal totalDue = installment.getPremiumAmount().add(installment.getPenaltyAmount());
        BigDecimal outstanding = totalDue.subtract(installment.getAmountPaid());

        installment.setPaymentStatus(switch (outstanding.compareTo(BigDecimal.ZERO)) {
            case -1, 0 -> "PAID";
            default -> installment.getAmountPaid().compareTo(BigDecimal.ZERO) > 0
                    ? "PARTIALLY_PAID" : "PENDING";
        });
    }

    /**
     * Check if all installments are paid and mark policy as fully paid.
     */
    private void checkPolicyFullyPaid(Policy policy) {
        List<PremiumInstallment> installments = premiumInstallmentRepository
                .findByPolicy_PolicyId(policy.getPolicyId());

        boolean allPaid = installments.stream()
                .allMatch(i -> "PAID".equals(i.getPaymentStatus()));

        if (allPaid) {
            policy.setPolicyStatus("FULLY_PAID");
            policyRepository.save(policy);
            log.info("Policy {} marked as FULLY_PAID", policy.getPolicyNumber());
        }
    }

    /**
     * Convert PremiumInstallment to InstallmentDetailRecord.
     */
    private InstallmentDetailRecord convertToInstallmentDetail(PremiumInstallment installment) {
        BigDecimal totalDue = installment.getPremiumAmount().add(installment.getPenaltyAmount());
        BigDecimal outstanding = totalDue.subtract(installment.getAmountPaid());
        boolean inGracePeriod = LocalDate.now().isBefore(installment.getGracePeriodEndDate());

        return new InstallmentDetailRecord(
                installment.getInstallmentId(),
                installment.getInstallmentNumber(),
                installment.getPremiumAmount(),
                installment.getDueDate(),
                installment.getGracePeriodEndDate(),
                installment.getPaymentStatus(),
                installment.getAmountPaid(),
                installment.getPenaltyAmount(),
                outstanding,
                inGracePeriod
        );
    }

    /**
     * Convert PremiumPayment to PremiumPaymentDTO.
     */
    private PremiumPaymentDTO convertToPaymentDTO(PremiumPayment payment) {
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
