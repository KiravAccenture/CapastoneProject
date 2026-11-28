package com.healthdekho.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Request record for generating personalized insurance recommendations.
 * Uses Java 21 Records for immutable data transfer.
 *
 * @param insuranceGoal Customer's insurance goals and preferences (required)
 * @param preferredPolicyTermYears Preferred policy term in years (optional, 1-30)
 * @param insuranceTypePreference Preferred type of insurance: LIFE, HEALTH, MOTOR, HOME, TRAVEL (optional)
 */
public record RecommendationRequestRecord(
        @NotBlank(message = "Insurance goal is required")
        @JsonProperty("insurance_goal")
        String insuranceGoal,

        @Min(value = 1, message = "Policy term must be at least 1 year")
        @Max(value = 30, message = "Policy term cannot exceed 30 years")
        @JsonProperty("preferred_policy_term_years")
        Integer preferredPolicyTermYears,

        @JsonProperty("insurance_type_preference")
        String insuranceTypePreference
) {
    /**
     * Compact constructor for validation
     */
    public RecommendationRequestRecord {
        if (insuranceGoal != null) {
            insuranceGoal = insuranceGoal.trim();
        }
    }
}
