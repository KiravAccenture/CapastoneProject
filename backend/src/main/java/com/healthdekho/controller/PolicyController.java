package com.healthdekho.controller;

import com.healthdekho.dto.PolicyDTO;
import com.healthdekho.dto.PolicyRegistrationRequest;
import com.healthdekho.dto.PolicyRegistrationResponse;
import com.healthdekho.service.PolicyService;
import com.healthdekho.service.PolicyRegistrationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/policies")
@Slf4j
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class PolicyController {

    @Autowired
    private PolicyService policyService;

    @Autowired
    private PolicyRegistrationService policyRegistrationService;

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<?> getCustomerPolicies(@PathVariable Long customerId) {
        log.info("Fetching policies for customer ID: {}", customerId);

        try {
            List<PolicyDTO> policies = policyService.getCustomerPolicies(customerId);

            if (policies.isEmpty()) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "No policies registered");
                return ResponseEntity.ok(response);
            }

            return ResponseEntity.ok(policies);
        } catch (Exception ex) {
            log.error("Error fetching policies: {}", ex.getMessage());
            throw new RuntimeException("Error fetching policies");
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerPolicy(@RequestBody Map<String, Object> requestBody) {
        log.info("Policy registration request received");

        try {
            Long customerId = ((Number) requestBody.get("customer_id")).longValue();
            Long productId = ((Number) requestBody.get("product_id")).longValue();
            String policyStartDateStr = (String) requestBody.get("policy_start_date");
            LocalDate policyStartDate = LocalDate.parse(policyStartDateStr);

            PolicyRegistrationRequest request = new PolicyRegistrationRequest(
                    customerId,
                    productId,
                    policyStartDate,
                    null
            );

            PolicyRegistrationResponse response = policyRegistrationService.registerPolicy(request);
            return ResponseEntity.ok(response);

        } catch (Exception ex) {
            log.error("Error registering policy: {}", ex.getMessage(), ex);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", ex.getMessage());
            errorResponse.put("message", "Policy registration failed");
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
}
