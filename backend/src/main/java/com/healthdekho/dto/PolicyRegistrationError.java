package com.healthdekho.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

/**
 * Error response DTO for policy registration failures.
 * Immutable record capturing error details with optional field-level validation errors.
 */
public record PolicyRegistrationError(
        @JsonProperty("error")
        String error,

        @JsonProperty("code")
        String code,

        @JsonProperty("validation_errors")
        Map<String, String> validationErrors
) {
    /**
     * Compact constructor for record validation.
     */
    public PolicyRegistrationError {
        // Record compact constructor for immutability
    }

    /**
     * Factory method to create error response without validation errors.
     */
    public static PolicyRegistrationError of(String error, String code) {
        return new PolicyRegistrationError(error, code, Map.of());
    }

    /**
     * Factory method to create error response with validation errors.
     */
    public static PolicyRegistrationError withValidationErrors(
            String error,
            String code,
            Map<String, String> validationErrors) {
        return new PolicyRegistrationError(error, code, validationErrors);
    }
}
