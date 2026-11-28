package com.healthdekho.controller;

import com.healthdekho.dto.PolicySearchCriteriaRequest;
import com.healthdekho.dto.PolicySearchResponse;
import com.healthdekho.service.PolicySearchService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST controller for advanced policy search.
 * Handles endpoints for searching policies by multiple criteria.
 */
@RestController
@RequestMapping("/api/policies/search")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
@Slf4j
public class PolicySearchController {

    @Autowired
    private PolicySearchService policySearchService;

    /**
     * Search for policies based on multiple criteria.
     * Supports searching by policy identifier, customer name, date of birth, or combinations.
     */
    @PostMapping
    public ResponseEntity<?> searchPolicies(@Valid @RequestBody PolicySearchCriteriaRequest request) {
        log.info("Advanced policy search - identifier: {}, name: {}, dob: {}",
                request.policyIdentifier(), request.customerName(), request.dateOfBirth());

        try {
            PolicySearchResponse response = policySearchService.searchPolicies(request);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.warn("Invalid search criteria: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            error.put("code", "INVALID_CRITERIA");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            log.error("Policy search failed", e);
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to search policies");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Health check endpoint.
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "Policy Search Service");
        health.put("message", "Policy search service is running");
        return ResponseEntity.ok(health);
    }
}
