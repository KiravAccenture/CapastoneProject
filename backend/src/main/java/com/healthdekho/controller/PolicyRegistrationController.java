package com.healthdekho.controller;

import com.healthdekho.dto.PolicyRegistrationRequest;
import com.healthdekho.dto.PolicyRegistrationResponse;
import com.healthdekho.exception.*;
import com.healthdekho.service.PolicyRegistrationService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST controller for policy registration.
 * Handles endpoints for registering new insurance policies with validation and automatic calculations.
 */
@RestController
@RequestMapping("/api/policies")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
@Slf4j
public class PolicyRegistrationController {

    @Autowired
    private PolicyRegistrationService policyRegistrationService;

    /**
     * Register a new insurance policy for a customer.
     * Performs comprehensive validation, automatic calculations, and installment generation.
     *
     * @param request PolicyRegistrationRequest with customer and product IDs
     * @return ResponseEntity with PolicyRegistrationResponse on success, error details on failure
     */
    @PostMapping("/register")
    public ResponseEntity<?> registerPolicy(
            @Valid @RequestBody PolicyRegistrationRequest request) {

        log.info("Received policy registration request for customer ID: {} with product ID: {}",
                request.customerId(), request.productId());

        try {
            PolicyRegistrationResponse response = policyRegistrationService.registerPolicy(request);
            log.info("Policy registered successfully: {}", response.policyNumber());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (DuplicatePolicyException e) {
            log.warn("Duplicate policy detected for customer {}: {}", e.getCustomerId(), e.getMessage());
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            errorResponse.put("code", "DUPLICATE_POLICY");
            errorResponse.put("customer_id", e.getCustomerId().toString());
            errorResponse.put("product_id", e.getProductId().toString());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);

        } catch (CustomerIneligibleException e) {
            log.warn("Customer ineligible for policy: {}", e.getMessage());
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            errorResponse.put("code", "CUSTOMER_INELIGIBLE");
            errorResponse.put("reason", e.getReason());
            if (e.getCustomerId() != null) {
                errorResponse.put("customer_id", e.getCustomerId().toString());
            }
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);

        } catch (InvalidPolicyDateException e) {
            log.warn("Invalid policy date: {}", e.getMessage());
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Invalid policy dates");
            errorResponse.put("code", "INVALID_DATES");
            errorResponse.put("field", e.getFieldName());
            errorResponse.put("message", e.getReason());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);

        } catch (InvalidPremiumException e) {
            log.warn("Invalid premium amount: {}", e.getMessage());
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Invalid premium values");
            errorResponse.put("code", "INVALID_PREMIUM");
            errorResponse.put("field", e.getFieldName());
            errorResponse.put("message", e.getReason());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);

        } catch (PolicyRegistrationException e) {
            log.error("Policy registration failed with error code {}: {}", e.getErrorCode(), e.getMessage());
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Policy registration failed");
            errorResponse.put("code", e.getErrorCode());
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);

        } catch (Exception e) {
            log.error("Unexpected error during policy registration", e);
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "An unexpected error occurred");
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    /**
     * Health check endpoint for policy registration service.
     *
     * @return Service health status
     */
    @GetMapping("/register/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "Policy Registration Service");
        health.put("message", "Policy registration service is running");
        return ResponseEntity.ok(health);
    }
}
