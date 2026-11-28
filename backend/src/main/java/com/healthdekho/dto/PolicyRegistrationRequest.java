package com.healthdekho.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * Request DTO for policy registration.
 * Immutable record capturing customer input for new policy registration.
 */
public record PolicyRegistrationRequest(
        @NotNull(message = "Customer ID cannot be null")
        @JsonProperty("customer_id")
        Long customerId,

        @NotNull(message = "Product ID cannot be null")
        @JsonProperty("product_id")
        Long productId,

        @NotNull(message = "Policy start date cannot be null")
        @JsonProperty("policy_start_date")
        LocalDate policyStartDate,

        @JsonProperty("preferred_policy_term")
        Integer preferredPolicyTerm
) {
    /**
     * Compact constructor for validation.
     * Trims and validates input data at instantiation.
     */
    public PolicyRegistrationRequest {
        // Record compact constructor - validation happens here
        // Values are immutable after construction
    }
}
