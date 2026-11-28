package com.healthdekho.service;

import com.healthdekho.repository.PolicyRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Year;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Service for generating unique policy numbers in HDK-YYYY-NNNNNN format.
 * Ensures thread-safe generation of sequential policy numbers.
 */
@Service
@Slf4j
public class PolicyNumberGenerationService {

    private final AtomicLong policyCounter = new AtomicLong(0);
    private volatile boolean initialized = false;

    @Autowired
    private PolicyRepository policyRepository;

    /**
     * Generate a unique policy number in HDK-YYYY-NNNNNN format.
     * Format: HDK-{currentYear}-{sequentialNumber padded to 6 digits}
     * Example: HDK-2026-000001, HDK-2026-000002
     *
     * @return Unique policy number string
     */
    public synchronized String generatePolicyNumber() {
        // Initialize counter from database on first call
        if (!initialized) {
            initializeCounter();
            initialized = true;
        }

        long nextSequence = policyCounter.incrementAndGet();
        String currentYear = String.valueOf(Year.now().getValue());
        String sequentialNumber = String.format("%06d", nextSequence);

        String policyNumber = "HDK-" + currentYear + "-" + sequentialNumber;
        log.debug("Generated policy number: {}", policyNumber);

        return policyNumber;
    }

    /**
     * Initialize the counter from the database.
     * Counts existing policies and sets counter to that value,
     * ensuring new policies get unique sequential numbers.
     */
    private void initializeCounter() {
        try {
            long currentYear = Year.now().getValue();
            String yearPrefix = "HDK-" + currentYear + "-";

            // Count policies created this year
            long policyCount = policyRepository.findAll().stream()
                    .filter(p -> p.getPolicyNumber() != null
                            && p.getPolicyNumber().startsWith(yearPrefix))
                    .count();

            policyCounter.set(policyCount);
            log.info("Policy counter initialized to: {}", policyCount);
        } catch (Exception e) {
            log.warn("Failed to initialize policy counter from database, starting from 0", e);
            policyCounter.set(0);
        }
    }

    /**
     * Reset the counter (useful for testing or year change).
     * Should only be called in controlled scenarios.
     */
    public synchronized void resetCounter() {
        policyCounter.set(0);
        initialized = false;
        log.info("Policy counter reset");
    }
}
