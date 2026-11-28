package com.healthdekho.dto;

import java.math.BigDecimal;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

/**
 * Immutable record for a single product recommendation.
 * Uses Java 21 Records with pattern matching support.
 * Implements Comparable for sorting recommendations by relevance.
 *
 * @param productId Database product ID
 * @param productCode Unique product code (e.g., LIFE001)
 * @param policyName Insurance product name
 * @param policyType Category: LIFE, HEALTH, MOTOR, HOME, TRAVEL
 * @param policyTermYears Policy duration in years
 * @param sumInsured Coverage amount
 * @param premiumFrequency Payment frequency: MONTHLY, QUARTERLY, HALF_YEARLY, YEARLY
 * @param premiumAmount Monthly/periodic premium amount
 * @param recommendationReason AI-generated rationale for recommendation
 * @param suitabilityDescription AI-generated suitability assessment
 */
public record ProductRecommendationRecord(
        @NotNull(message = "Product ID cannot be null")
        @JsonProperty("product_id")
        Long productId,

        @NotBlank(message = "Product code is required")
        @JsonProperty("product_code")
        String productCode,

        @NotBlank(message = "Policy name is required")
        @JsonProperty("policy_name")
        String policyName,

        @NotBlank(message = "Policy type is required")
        @JsonProperty("policy_type")
        String policyType,

        @Positive(message = "Policy term must be positive")
        @JsonProperty("policy_term_years")
        Integer policyTermYears,

        @Positive(message = "Sum insured must be positive")
        @JsonProperty("sum_insured")
        BigDecimal sumInsured,

        @NotBlank(message = "Premium frequency is required")
        @JsonProperty("premium_frequency")
        String premiumFrequency,

        @Positive(message = "Premium amount must be positive")
        @JsonProperty("premium_amount")
        BigDecimal premiumAmount,

        @NotBlank(message = "Recommendation reason is required")
        @JsonProperty("recommendation_reason")
        String recommendationReason,

        @NotBlank(message = "Suitability description is required")
        @JsonProperty("suitability_description")
        String suitabilityDescription
) implements Comparable<ProductRecommendationRecord> {

    /**
     * Compact constructor for validation
     */
    public ProductRecommendationRecord {
        // Validation is handled via annotations
        // Compact constructor can add additional logic if needed
    }

    /**
     * Compare recommendations by product type and sum insured (descending).
     * Used for sorting recommendations by relevance.
     *
     * @param other Another recommendation to compare with
     * @return Comparison result for sorting
     */
    @Override
    public int compareTo(ProductRecommendationRecord other) {
        // Sort by policy type first (alphabetically)
        int typeComparison = this.policyType.compareTo(other.policyType);
        if (typeComparison != 0) {
            return typeComparison;
        }

        // Then by sum insured (descending - higher coverage first)
        return other.sumInsured.compareTo(this.sumInsured);
    }

    /**
     * Get recommendation summary for logging and display
     *
     * @return Human-readable summary
     */
    public String getSummary() {
        return String.format("%s (%s): %s - Recommended because: %s",
                policyName, productCode, policyType, recommendationReason);
    }
}
