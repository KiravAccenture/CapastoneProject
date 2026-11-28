package com.healthdekho.controller;

import com.healthdekho.dto.*;
import com.healthdekho.exception.*;
import com.healthdekho.service.PaymentProcessingService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST controller for premium payment processing and policy search.
 * Handles endpoints for recording payments, retrieving payment history, and searching policies.
 */
@RestController
@RequestMapping("/api/premiums")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
@Slf4j
public class PremiumPaymentController {

    @Autowired
    private PaymentProcessingService paymentProcessingService;

    /**
     * Search for a policy by policy identifier and retrieve full details with installment schedule.
     */
    @PostMapping("/search-policy")
    public ResponseEntity<?> searchPolicy(@Valid @RequestBody PolicySearchRequest request) {
        log.info("Policy search request for identifier: {}", request.policyIdentifier());

        try {
            PolicyDetailResponse response = paymentProcessingService.searchPolicy(request);
            return ResponseEntity.ok(response);
        } catch (PolicyNotFoundException e) {
            log.warn("Policy not found: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            error.put("code", "POLICY_NOT_FOUND");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        } catch (Exception e) {
            log.error("Policy search failed", e);
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to search policy");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Record premium payments for one or more installments.
     */
    @PostMapping("/record-payment")
    public ResponseEntity<?> recordPayment(@Valid @RequestBody PaymentRecordingRequest request) {
        log.info("Recording payments for policy ID: {}, count: {}",
                request.policyId(), request.installmentPayments().size());

        try {
            PaymentProcessingResponse response = paymentProcessingService.recordPremiumPayment(request);
            return ResponseEntity.ok(response);
        } catch (OverpaymentException e) {
            log.warn("Overpayment detected: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            error.put("code", "OVERPAYMENT_DETECTED");
            error.put("installment_id", e.getInstallmentId().toString());
            error.put("paid_amount", e.getPaidAmount().toString());
            error.put("outstanding_amount", e.getOutstandingAmount().toString());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (DuplicatePaymentException e) {
            log.warn("Duplicate payment: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            error.put("code", "DUPLICATE_PAYMENT");
            error.put("receipt_number", e.getReceiptNumber());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
        } catch (PolicyNotFoundException e) {
            log.warn("Policy not found: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            error.put("code", "POLICY_NOT_FOUND");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        } catch (PaymentProcessingException e) {
            log.error("Payment processing error: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            error.put("code", e.getErrorCode());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        } catch (Exception e) {
            log.error("Unexpected error recording payment", e);
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to record payment");
            error.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    /**
     * Retrieve payment history for a specific installment.
     */
    @GetMapping("/payment-history/{installmentId}")
    public ResponseEntity<?> getPaymentHistory(@PathVariable Long installmentId) {
        log.debug("Fetching payment history for installment ID: {}", installmentId);

        try {
            List<PremiumPaymentDTO> history = paymentProcessingService.getPaymentHistory(installmentId);
            return ResponseEntity.ok(history);
        } catch (PaymentProcessingException e) {
            log.warn("Error fetching payment history: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            error.put("code", e.getErrorCode());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        } catch (Exception e) {
            log.error("Error fetching payment history", e);
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to fetch payment history");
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
        health.put("service", "Premium Payment Processing Service");
        health.put("message", "Premium payment service is running");
        return ResponseEntity.ok(health);
    }
}
