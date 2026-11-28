package com.healthdekho.exception;

/**
 * Exception thrown when a requested policy cannot be found.
 * Used when policy search or retrieval fails.
 */
public class PolicyNotFoundException extends RuntimeException {

    private Long policyId;
    private String policyNumber;

    public PolicyNotFoundException(Long policyId) {
        super("Policy not found with ID: " + policyId);
        this.policyId = policyId;
    }

    public PolicyNotFoundException(String policyNumber, boolean byNumber) {
        super("Policy not found with number: " + policyNumber);
        this.policyNumber = policyNumber;
    }

    public PolicyNotFoundException(String message, Long policyId, String policyNumber) {
        super(message);
        this.policyId = policyId;
        this.policyNumber = policyNumber;
    }

    public Long getPolicyId() {
        return policyId;
    }

    public String getPolicyNumber() {
        return policyNumber;
    }
}
