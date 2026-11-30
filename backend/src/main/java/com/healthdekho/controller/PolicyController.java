package com.healthdekho.controller;

import com.healthdekho.dto.PolicyDTO;
import com.healthdekho.service.PolicyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
}
