package com.healthdekho.dto;

import java.util.List;
import java.util.Collections;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;

/**
 * Response record containing AI-generated recommendations.
 * Uses Java 21 Records for immutable response payload.
 *
 * @param recommendations List of recommended products
 * @param analysisNotes Summary of analysis performed by AI
 * @param totalRecommendations Total count of recommendations generated
 */
public record RecommendationResponseRecord(
        @NotEmpty(message = "Recommendations list cannot be empty")
        @JsonProperty("recommendations")
        List<ProductRecommendationRecord> recommendations,

        @NotNull(message = "Analysis notes cannot be null")
        @JsonProperty("analysis_notes")
        String analysisNotes,

        @JsonProperty("total_recommendations")
        int totalRecommendations
) {
    /**
     * Compact constructor for immutability and validation
     */
    public RecommendationResponseRecord {
        // Ensure immutability by converting to unmodifiable list
        recommendations = Collections.unmodifiableList(recommendations);

        // Validate that totalRecommendations matches actual list size
        if (totalRecommendations != recommendations.size()) {
            throw new IllegalArgumentException(
                    "Total recommendations count (%d) must match list size (%d)"
                            .formatted(totalRecommendations, recommendations.size())
            );
        }
    }

    /**
     * Factory method to create a response with sorted recommendations
     *
     * @param recommendations Unsorted list of recommendations
     * @param analysisNotes Analysis summary from AI
     * @return RecommendationResponseRecord with sorted recommendations
     */
    public static RecommendationResponseRecord ofSorted(
            List<ProductRecommendationRecord> recommendations,
            String analysisNotes) {

        List<ProductRecommendationRecord> sorted = recommendations.stream()
                .sorted()
                .toList();

        return new RecommendationResponseRecord(sorted, analysisNotes, sorted.size());
    }

    /**
     * Get all recommendation reasons for logging/audit
     *
     * @return String with all reasons joined
     */
    public String getAllReasonsSummary() {
        return recommendations.stream()
                .map(r -> String.format("%s: %s", r.policyName(), r.recommendationReason()))
                .reduce((a, b) -> a + "\n" + b)
                .orElse("No recommendations");
    }

    /**
     * Check if any recommendation matches a specific product
     *
     * @param productId Product ID to search for
     * @return true if product is in recommendations
     */
    public boolean containsProduct(Long productId) {
        return recommendations.stream()
                .anyMatch(r -> r.productId().equals(productId));
    }
}
