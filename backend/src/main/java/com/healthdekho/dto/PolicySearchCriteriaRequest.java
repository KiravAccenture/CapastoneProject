package com.healthdekho.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.time.LocalDate;

/**
 * Request DTO for advanced policy search (FR-5).
 * Supports search by policy identifier, customer name, date of birth, or combinations.
 * Immutable record with pagination support.
 */
public record PolicySearchCriteriaRequest(
        @JsonProperty("policy_identifier")
        String policyIdentifier,

        @JsonProperty("customer_name")
        String customerName,

        @JsonProperty("date_of_birth")
        LocalDate dateOfBirth,

        @Min(value = 0, message = "Page number must be >= 0")
        @JsonProperty("page")
        int page,

        @Min(value = 1, message = "Page size must be >= 1")
        @Max(value = 100, message = "Page size cannot exceed 100")
        @JsonProperty("page_size")
        int pageSize
) {
    /**
     * Compact constructor for validation.
     * Ensures at least one search field is provided.
     */
    public PolicySearchCriteriaRequest {
        if ((policyIdentifier == null || policyIdentifier.isBlank()) &&
            (customerName == null || customerName.isBlank()) &&
            dateOfBirth == null) {
            throw new IllegalArgumentException("At least one search field (policyIdentifier, customerName, or dateOfBirth) is required");
        }
    }

    /**
     * Factory method with default pagination values.
     */
    public static PolicySearchCriteriaRequest of(
            String policyIdentifier,
            String customerName,
            LocalDate dateOfBirth) {
        return new PolicySearchCriteriaRequest(policyIdentifier, customerName, dateOfBirth, 0, 20);
    }
}
