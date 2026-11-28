package com.healthdekho.controller;

import com.healthdekho.dto.RecommendationRequestRecord;
import com.healthdekho.dto.RecommendationResponseRecord;
import com.healthdekho.dto.PolicyRecommendationDTO;
import com.healthdekho.exception.IneligibleCustomerException;
import com.healthdekho.exception.AiServiceUnavailableException;
import com.healthdekho.exception.RecommendationGenerationException;
import com.healthdekho.service.AiRecommendationService;
import com.healthdekho.service.PolicyRecommendationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST controller for insurance recommendations.
 * Handles endpoints for generating and retrieving personalized recommendations.
 */
@RestController
@RequestMapping("/api/recommendations")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
@Slf4j
public class RecommendationController {

    @Autowired
    private AiRecommendationService aiRecommendationService;

    @Autowired
    private PolicyRecommendationService policyRecommendationService;

    /**
     * Generate personalized recommendations for a customer.
     * Uses Spring AI to analyze customer profile and generate recommendations.
     *
     * @param customerId ID of the customer
     * @param request Recommendation request with goals and preferences
     * @return RecommendationResponseRecord with AI-generated recommendations
     */
    @PostMapping("/generate/{customerId}")
    public ResponseEntity<?> generateRecommendations(
            @PathVariable Long customerId,
            @Valid @RequestBody RecommendationRequestRecord request) {

        log.info("Received recommendation request for customer ID: {} with goal: {}",
                customerId, request.insuranceGoal());

        try {
            // Generate recommendations using Spring AI
            RecommendationResponseRecord response = aiRecommendationService
                    .generateRecommendations(customerId, request);

            // Persist recommendations to database
            policyRecommendationService.persistRecommendations(customerId, response);

            log.info("Successfully generated and persisted {} recommendations for customer ID: {}",
                    response.totalRecommendations(), customerId);

            return ResponseEntity.ok(response);

        } catch (IneligibleCustomerException e) {
            log.warn("Customer ineligible for recommendations: {}", e.getMessage());
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            errorResponse.put("reason", e.getReason());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);

        } catch (AiServiceUnavailableException e) {
            log.error("AI service unavailable: {}", e.getMessage());
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "AI service is currently unavailable");
            errorResponse.put("details", e.getServiceType() + " service error");
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(errorResponse);

        } catch (RecommendationGenerationException e) {
            log.error("Error generating recommendations: {}", e.getErrorCode(), e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to generate recommendations");
            errorResponse.put("code", e.getErrorCode());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);

        } catch (Exception e) {
            log.error("Unexpected error in recommendation generation", e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "An unexpected error occurred");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Get previously generated recommendations for a customer.
     *
     * @param customerId ID of the customer
     * @return List of previously saved recommendations
     */
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<PolicyRecommendationDTO>> getCustomerRecommendations(
            @PathVariable Long customerId) {

        log.debug("Fetching recommendations for customer ID: {}", customerId);

        try {
            List<PolicyRecommendationDTO> recommendations = policyRecommendationService
                    .getRecommendationsForCustomer(customerId);

            log.info("Found {} recommendations for customer ID: {}",
                    recommendations.size(), customerId);

            return ResponseEntity.ok(recommendations);

        } catch (Exception e) {
            log.error("Error fetching recommendations for customer ID: {}", customerId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Get details of a specific recommendation.
     *
     * @param recommendationId ID of the recommendation
     * @return PolicyRecommendationDTO with recommendation details
     */
    @GetMapping("/{recommendationId}")
    public ResponseEntity<PolicyRecommendationDTO> getRecommendationDetails(
            @PathVariable Long recommendationId) {

        log.debug("Fetching recommendation details for ID: {}", recommendationId);

        try {
            PolicyRecommendationDTO recommendation = policyRecommendationService
                    .getRecommendationById(recommendationId)
                    .map(dto -> dto)
                    .orElse(null);

            if (recommendation == null) {
                log.warn("Recommendation not found with ID: {}", recommendationId);
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(recommendation);

        } catch (Exception e) {
            log.error("Error fetching recommendation ID: {}", recommendationId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Health check endpoint for recommendation service
     *
     * @return Service health status
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "Recommendation Engine");
        health.put("message", "AI recommendation service is running");
        return ResponseEntity.ok(health);
    }
}
