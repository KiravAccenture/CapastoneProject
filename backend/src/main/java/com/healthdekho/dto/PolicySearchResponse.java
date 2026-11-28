package com.healthdekho.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Response DTO for advanced policy search (FR-5).
 * Immutable record containing search results with pagination metadata.
 */
public record PolicySearchResponse(
        @JsonProperty("results")
        List<PolicySearchResultRecord> results,

        @JsonProperty("total_count")
        int totalCount,

        @JsonProperty("page_number")
        int pageNumber,

        @JsonProperty("page_size")
        int pageSize,

        @JsonProperty("total_pages")
        int totalPages,

        @JsonProperty("message")
        String message
) {
    /**
     * Factory method to create response with no results.
     */
    public static PolicySearchResponse empty(int pageSize) {
        return new PolicySearchResponse(
                List.of(),
                0,
                0,
                pageSize,
                0,
                "No policies found matching the search criteria"
        );
    }
}
