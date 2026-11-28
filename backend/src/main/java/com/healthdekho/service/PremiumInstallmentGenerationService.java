package com.healthdekho.service;

import com.healthdekho.entity.Policy;
import com.healthdekho.entity.PremiumInstallment;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for generating premium installment schedules.
 * Calculates due dates and grace periods based on payment frequency and policy term.
 */
@Service
@Slf4j
public class PremiumInstallmentGenerationService {

    /**
     * Generate a complete premium installment schedule for a policy.
     *
     * @param policy The policy entity
     * @param startDate Policy start date (first installment due date)
     * @param policyTermYears Total policy term in years
     * @param premiumFrequency Payment frequency (MONTHLY, QUARTERLY, HALF_YEARLY, YEARLY)
     * @param premiumAmount Amount per installment
     * @return List of generated PremiumInstallment entities
     */
    public List<PremiumInstallment> generateInstallmentSchedule(
            Policy policy,
            LocalDate startDate,
            Integer policyTermYears,
            String premiumFrequency,
            BigDecimal premiumAmount) {

        log.info("Generating installment schedule for policy: {}, frequency: {}, term: {} years",
                policy.getPolicyId(), premiumFrequency, policyTermYears);

        List<PremiumInstallment> installments = new ArrayList<>();

        // Calculate total number of installments
        int installmentCount = calculateInstallmentCount(policyTermYears, premiumFrequency);
        log.debug("Total installments to generate: {}", installmentCount);

        // Generate each installment
        for (int i = 1; i <= installmentCount; i++) {
            LocalDate dueDate = calculateDueDate(startDate, i, premiumFrequency);
            LocalDate gracePeriodEndDate = dueDate.plusMonths(1);

            PremiumInstallment installment = new PremiumInstallment();
            installment.setPolicy(policy);
            installment.setInstallmentNumber(i);
            installment.setDueDate(dueDate);
            installment.setGracePeriodEndDate(gracePeriodEndDate);
            installment.setPremiumAmount(premiumAmount);
            installment.setPaymentStatus("PENDING");
            installment.setPenaltyAmount(BigDecimal.ZERO);
            installment.setAmountPaid(BigDecimal.ZERO);

            installments.add(installment);
            log.debug("Generated installment {}: due {} grace until {}",
                    i, dueDate, gracePeriodEndDate);
        }

        log.info("Successfully generated {} installments", installments.size());
        return installments;
    }

    /**
     * Calculate total number of installments based on term and frequency.
     *
     * @param policyTermYears Policy term in years
     * @param premiumFrequency Payment frequency
     * @return Total installment count
     */
    private int calculateInstallmentCount(Integer policyTermYears, String premiumFrequency) {
        int frequencyMultiplier = switch (premiumFrequency.toUpperCase()) {
            case "MONTHLY" -> 12;
            case "QUARTERLY" -> 4;
            case "HALF_YEARLY" -> 2;
            case "YEARLY" -> 1;
            default -> {
                log.warn("Unknown frequency: {}, defaulting to YEARLY", premiumFrequency);
                yield 1;
            }
        };

        return policyTermYears * frequencyMultiplier;
    }

    /**
     * Calculate due date for a specific installment.
     * Uses temporal arithmetic to add months/quarters/years from start date.
     *
     * @param startDate First installment due date (policy start date)
     * @param installmentNumber The installment number (1-based)
     * @param premiumFrequency Payment frequency
     * @return Calculated due date
     */
    private LocalDate calculateDueDate(
            LocalDate startDate,
            int installmentNumber,
            String premiumFrequency) {

        int monthsToAdd = switch (premiumFrequency.toUpperCase()) {
            case "MONTHLY" -> installmentNumber - 1;
            case "QUARTERLY" -> (installmentNumber - 1) * 3;
            case "HALF_YEARLY" -> (installmentNumber - 1) * 6;
            case "YEARLY" -> (installmentNumber - 1) * 12;
            default -> installmentNumber - 1;
        };

        return startDate.plusMonths(monthsToAdd);
    }

    /**
     * Validate installment generation parameters.
     *
     * @param policyTermYears Policy term
     * @param premiumAmount Premium amount
     * @throws IllegalArgumentException if parameters are invalid
     */
    public void validateInstallmentGenerationParameters(
            Integer policyTermYears,
            BigDecimal premiumAmount) {

        if (policyTermYears == null || policyTermYears <= 0) {
            throw new IllegalArgumentException("Policy term must be greater than 0");
        }

        if (premiumAmount == null || premiumAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Premium amount must be greater than 0");
        }
    }
}
