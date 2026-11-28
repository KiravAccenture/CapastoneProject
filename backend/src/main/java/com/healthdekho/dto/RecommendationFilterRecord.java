package com.healthdekho.dto;

import java.util.Set;
import java.util.List;
import java.util.Collections;

/**
 * Filter record for processing recommendation requests.
 * Encapsulates customer eligibility data and product filtering criteria.
 * Uses Java 21 Records for type-safe, immutable data transfer.
 *
 * @param customerAge Age of the customer (calculated from DOB)
 * @param excludedProductIds Product IDs already owned by customer
 * @param availableProductIds Product IDs eligible for recommendation
 */
public record RecommendationFilterRecord(
        int customerAge,
        Set<Long> excludedProductIds,
        List<Long> availableProductIds
) {
    /**
     * Compact constructor to ensure immutability
     */
    public RecommendationFilterRecord {
        // Convert to immutable copies
        excludedProductIds = Collections.unmodifiableSet(excludedProductIds);
        availableProductIds = Collections.unmodifiableList(availableProductIds);
    }

    /**
     * Check if a product is available for recommendation
     *
     * @param productId Product ID to check
     * @return true if product is available and not excluded
     */
    public boolean isProductAvailable(Long productId) {
        return availableProductIds.contains(productId) && !excludedProductIds.contains(productId);
    }

    /**
     * Get count of available products
     *
     * @return Number of products available for recommendation
     */
    public int getAvailableProductCount() {
        return availableProductIds.size() - (int) availableProductIds.stream()
                .filter(excludedProductIds::contains)
                .count();
    }
}
