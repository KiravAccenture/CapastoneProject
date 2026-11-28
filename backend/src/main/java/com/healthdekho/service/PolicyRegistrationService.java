package com.healthdekho.service;

import com.healthdekho.dto.PolicyRegistrationRequest;
import com.healthdekho.dto.PolicyRegistrationResponse;
import com.healthdekho.entity.Customer;
import com.healthdekho.entity.Policy;
import com.healthdekho.entity.Product;
import com.healthdekho.entity.PremiumInstallment;
import com.healthdekho.exception.*;
import com.healthdekho.repository.CustomerRepository;
import com.healthdekho.repository.PolicyRepository;
import com.healthdekho.repository.ProductRepository;
import com.healthdekho.repository.PremiumInstallmentRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Optional;

/**
 * Service for policy registration with comprehensive validation and automatic calculations.
 * Orchestrates policy number generation, installment scheduling, and database persistence.
 */
@Service
@Slf4j
public class PolicyRegistrationService {

    @Autowired
    private PolicyRepository policyRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private PremiumInstallmentRepository premiumInstallmentRepository;

    @Autowired
    private PolicyNumberGenerationService policyNumberGenerationService;

    @Autowired
    private PremiumInstallmentGenerationService premiumInstallmentGenerationService;

    /**
     * Register a new policy with comprehensive validation and automatic calculations.
     *
     * @param request PolicyRegistrationRequest with customer and product IDs
     * @return PolicyRegistrationResponse with policy details
     * @throws DuplicatePolicyException if customer already owns this product policy
     * @throws CustomerIneligibleException if customer age outside product range
     * @throws InvalidPolicyDateException if policy dates are invalid
     * @throws InvalidPremiumException if premium values are invalid
     * @throws PolicyRegistrationException for other registration failures
     */
    @Transactional
    public PolicyRegistrationResponse registerPolicy(PolicyRegistrationRequest request) {
        log.info("Registering policy for customer ID: {} with product ID: {}",
                request.customerId(), request.productId());

        try {
            // Validate request
            validateRegistrationRequest(request);

            // Fetch customer
            Customer customer = customerRepository.findById(request.customerId())
                    .orElseThrow(() -> new PolicyRegistrationException(
                            "Customer not found with ID: " + request.customerId(),
                            "CUSTOMER_NOT_FOUND"
                    ));

            // Fetch product
            Product product = productRepository.findById(request.productId())
                    .orElseThrow(() -> new PolicyRegistrationException(
                            "Product not found with ID: " + request.productId(),
                            "PRODUCT_NOT_FOUND"
                    ));

            // Check eligibility
            checkCustomerEligibility(customer, product);

            // Check for duplicate policy
            checkDuplicatePolicy(customer, product);

            // Calculate policy details
            LocalDate policyStartDate = request.policyStartDate();
            int policyTermYears = request.preferredPolicyTerm() != null
                    ? request.preferredPolicyTerm()
                    : product.getPolicyTermYears();

            LocalDate policyMaturityDate = policyStartDate.plusYears(policyTermYears);

            // Validate calculated dates
            validatePolicyDates(policyStartDate, policyMaturityDate);

            // Calculate total premium payable
            BigDecimal totalPremiumPayable = calculateTotalPremiumPayable(
                    product.getPremiumAmount(),
                    product.getPremiumFrequency(),
                    policyTermYears
            );

            // Generate unique policy number
            String policyNumber = policyNumberGenerationService.generatePolicyNumber();

            // Create policy entity
            Policy policy = new Policy();
            policy.setCustomer(customer);
            policy.setProduct(product);
            policy.setPolicyNumber(policyNumber);
            policy.setPolicyStartDate(policyStartDate);
            policy.setPolicyMaturityDate(policyMaturityDate);
            policy.setTotalPremiumPayable(totalPremiumPayable);
            policy.setPolicyStatus("ACTIVE");

            // Save policy
            Policy savedPolicy = policyRepository.save(policy);
            log.info("Policy created with ID: {} and number: {}", savedPolicy.getPolicyId(), policyNumber);

            // Generate installment schedule
            List<PremiumInstallment> installments = premiumInstallmentGenerationService
                    .generateInstallmentSchedule(
                            savedPolicy,
                            policyStartDate,
                            policyTermYears,
                            product.getPremiumFrequency(),
                            product.getPremiumAmount()
                    );

            // Save all installments
            premiumInstallmentRepository.saveAll(installments);
            log.info("Saved {} installments for policy ID: {}", installments.size(), savedPolicy.getPolicyId());

            // Build response
            PolicyRegistrationResponse response = new PolicyRegistrationResponse(
                    savedPolicy.getPolicyId(),
                    policyNumber,
                    "Policy registered successfully",
                    customer.getCustomerId(),
                    policyStartDate,
                    policyMaturityDate,
                    totalPremiumPayable,
                    installments.size()
            );

            log.info("Policy registration completed successfully for customer ID: {}",
                    customer.getCustomerId());

            return response;

        } catch (DuplicatePolicyException | CustomerIneligibleException |
                 InvalidPolicyDateException | InvalidPremiumException |
                 PolicyRegistrationException e) {
            log.warn("Policy registration validation failed: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error during policy registration", e);
            throw new PolicyRegistrationException(
                    "Failed to register policy: " + e.getMessage(),
                    e,
                    "REGISTRATION_FAILED"
            );
        }
    }

    /**
     * Validate registration request fields.
     *
     * @param request PolicyRegistrationRequest
     * @throws PolicyRegistrationException if validation fails
     */
    private void validateRegistrationRequest(PolicyRegistrationRequest request) {
        if (request.customerId() == null || request.customerId() <= 0) {
            throw new PolicyRegistrationException(
                    "Customer ID must be a positive number",
                    "INVALID_CUSTOMER_ID"
            );
        }

        if (request.productId() == null || request.productId() <= 0) {
            throw new PolicyRegistrationException(
                    "Product ID must be a positive number",
                    "INVALID_PRODUCT_ID"
            );
        }

        if (request.policyStartDate() == null) {
            throw new PolicyRegistrationException(
                    "Policy start date cannot be null",
                    "INVALID_START_DATE"
            );
        }

        if (request.preferredPolicyTerm() != null && request.preferredPolicyTerm() <= 0) {
            throw new PolicyRegistrationException(
                    "Preferred policy term must be greater than 0",
                    "INVALID_TERM"
            );
        }
    }

    /**
     * Check customer eligibility for the product.
     * Validates age against product eligibility range.
     *
     * @param customer Customer entity
     * @param product Product entity
     * @throws CustomerIneligibleException if customer age is outside eligibility range
     */
    private void checkCustomerEligibility(Customer customer, Product product) {
        int customerAge = Period.between(customer.getDateOfBirth(), LocalDate.now()).getYears();

        if (customerAge < product.getMinEntryAge()) {
            throw new CustomerIneligibleException(
                    customer.getCustomerId(),
                    "Customer age " + customerAge + " is below minimum eligibility age " + product.getMinEntryAge(),
                    "AGE_TOO_LOW"
            );
        }

        if (customerAge > product.getMaxEntryAge()) {
            throw new CustomerIneligibleException(
                    customer.getCustomerId(),
                    "Customer age " + customerAge + " exceeds maximum eligibility age " + product.getMaxEntryAge(),
                    "AGE_TOO_HIGH"
            );
        }

        log.debug("Customer age {} is within eligibility range [{}-{}]",
                customerAge, product.getMinEntryAge(), product.getMaxEntryAge());
    }

    /**
     * Check if customer already owns a policy for the same product.
     *
     * @param customer Customer entity
     * @param product Product entity
     * @throws DuplicatePolicyException if duplicate policy exists
     */
    private void checkDuplicatePolicy(Customer customer, Product product) {
        Optional<Policy> existingPolicy = policyRepository.findByCustomerAndProduct(customer, product);

        if (existingPolicy.isPresent()) {
            throw new DuplicatePolicyException(
                    customer.getCustomerId(),
                    product.getProductId(),
                    "Customer already owns a policy for this product. One policy per product per customer is allowed."
            );
        }

        log.debug("No duplicate policy found for customer {} and product {}",
                customer.getCustomerId(), product.getProductId());
    }

    /**
     * Validate policy dates.
     *
     * @param policyStartDate Policy start date
     * @param policyMaturityDate Policy maturity date
     * @throws InvalidPolicyDateException if dates are invalid
     */
    private void validatePolicyDates(LocalDate policyStartDate, LocalDate policyMaturityDate) {
        if (policyStartDate.isBefore(LocalDate.now())) {
            throw new InvalidPolicyDateException(
                    "policyStartDate",
                    "Policy start date cannot be in the past"
            );
        }

        if (!policyMaturityDate.isAfter(policyStartDate)) {
            throw new InvalidPolicyDateException(
                    "policyMaturityDate",
                    "Policy maturity date must be after policy start date"
            );
        }

        log.debug("Policy dates validated: start {} maturity {}", policyStartDate, policyMaturityDate);
    }

    /**
     * Calculate total premium payable based on frequency and term.
     *
     * @param premiumAmount Premium amount per installment
     * @param premiumFrequency Payment frequency (MONTHLY, QUARTERLY, HALF_YEARLY, YEARLY)
     * @param policyTermYears Policy term in years
     * @return Total premium payable
     * @throws InvalidPremiumException if premium values are invalid
     */
    private BigDecimal calculateTotalPremiumPayable(
            BigDecimal premiumAmount,
            String premiumFrequency,
            Integer policyTermYears) {

        if (premiumAmount == null || premiumAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidPremiumException(
                    "premiumAmount",
                    premiumAmount,
                    "Premium amount must be greater than 0"
            );
        }

        if (policyTermYears == null || policyTermYears <= 0) {
            throw new InvalidPremiumException(
                    "policyTermYears",
                    new BigDecimal(policyTermYears != null ? policyTermYears : -1),
                    "Policy term must be greater than 0"
            );
        }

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

        int installmentCount = policyTermYears * frequencyMultiplier;
        BigDecimal totalPremium = premiumAmount.multiply(new BigDecimal(installmentCount));

        log.debug("Calculated total premium: {} for {} installments of {} each",
                totalPremium, installmentCount, premiumAmount);

        return totalPremium;
    }
}
