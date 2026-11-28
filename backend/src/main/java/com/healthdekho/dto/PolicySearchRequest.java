package com.healthdekho.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for simple policy search (FR-4).
 * Searches policies by policy identifier/number.
 */
public record PolicySearchRequest(
        @NotBlank(message = "Policy identifier cannot be blank")
        @JsonProperty("policy_identifier")
        String policyIdentifier
) {}
