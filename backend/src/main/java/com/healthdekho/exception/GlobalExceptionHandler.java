package com.healthdekho.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleRuntimeException(RuntimeException ex) {
        log.error("RuntimeException occurred: {}", ex.getMessage());

        Map<String, String> response = new HashMap<>();
        response.put("error", ex.getMessage());
        response.put("status", "UNAUTHORIZED");

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationException(MethodArgumentNotValidException ex) {
        log.error("Validation error occurred");

        Map<String, String> response = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                response.put(error.getField(), error.getDefaultMessage())
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(IneligibleCustomerException.class)
    public ResponseEntity<Map<String, String>> handleIneligibleCustomerException(
            IneligibleCustomerException ex) {
        log.warn("Ineligible customer exception: {}", ex.getMessage());

        Map<String, String> response = new HashMap<>();
        response.put("error", ex.getMessage());
        response.put("reason", ex.getReason());
        if (ex.getCustomerId() != null) {
            response.put("customer_id", ex.getCustomerId().toString());
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(AiServiceUnavailableException.class)
    public ResponseEntity<Map<String, String>> handleAiServiceUnavailableException(
            AiServiceUnavailableException ex) {
        log.error("AI service unavailable: {}", ex.getMessage());

        Map<String, String> response = new HashMap<>();
        response.put("error", "AI recommendation service is currently unavailable");
        response.put("service", ex.getServiceType());
        response.put("message", ex.getMessage());

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
    }

    @ExceptionHandler(RecommendationGenerationException.class)
    public ResponseEntity<Map<String, String>> handleRecommendationGenerationException(
            RecommendationGenerationException ex) {
        log.error("Recommendation generation failed with code: {}", ex.getErrorCode(), ex);

        Map<String, String> response = new HashMap<>();
        response.put("error", "Failed to generate recommendations");
        response.put("code", ex.getErrorCode());
        response.put("message", ex.getMessage());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    @ExceptionHandler(DuplicatePolicyException.class)
    public ResponseEntity<Map<String, String>> handleDuplicatePolicyException(
            DuplicatePolicyException ex) {
        log.warn("Duplicate policy detected: {}", ex.getMessage());

        Map<String, String> response = new HashMap<>();
        response.put("error", ex.getMessage());
        response.put("code", "DUPLICATE_POLICY");
        response.put("customer_id", ex.getCustomerId().toString());
        response.put("product_id", ex.getProductId().toString());
        response.put("reason", ex.getReason());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(CustomerIneligibleException.class)
    public ResponseEntity<Map<String, String>> handleCustomerIneligibleException(
            CustomerIneligibleException ex) {
        log.warn("Customer ineligible for policy: {}", ex.getMessage());

        Map<String, String> response = new HashMap<>();
        response.put("error", ex.getMessage());
        response.put("code", "CUSTOMER_INELIGIBLE");
        response.put("reason", ex.getReason());
        if (ex.getCustomerId() != null) {
            response.put("customer_id", ex.getCustomerId().toString());
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(InvalidPolicyDateException.class)
    public ResponseEntity<Map<String, String>> handleInvalidPolicyDateException(
            InvalidPolicyDateException ex) {
        log.warn("Invalid policy date: {}", ex.getMessage());

        Map<String, String> response = new HashMap<>();
        response.put("error", "Invalid policy dates");
        response.put("code", "INVALID_DATES");
        if (ex.getFieldName() != null) {
            response.put("field", ex.getFieldName());
        }
        response.put("message", ex.getReason());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(InvalidPremiumException.class)
    public ResponseEntity<Map<String, String>> handleInvalidPremiumException(
            InvalidPremiumException ex) {
        log.warn("Invalid premium amount: {}", ex.getMessage());

        Map<String, String> response = new HashMap<>();
        response.put("error", "Invalid premium values");
        response.put("code", "INVALID_PREMIUM");
        if (ex.getFieldName() != null) {
            response.put("field", ex.getFieldName());
        }
        response.put("message", ex.getReason());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(PolicyRegistrationException.class)
    public ResponseEntity<Map<String, String>> handlePolicyRegistrationException(
            PolicyRegistrationException ex) {
        log.error("Policy registration failed with error code {}: {}", ex.getErrorCode(), ex.getMessage());

        Map<String, String> response = new HashMap<>();
        response.put("error", "Policy registration failed");
        response.put("code", ex.getErrorCode());
        response.put("message", ex.getMessage());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(OverpaymentException.class)
    public ResponseEntity<Map<String, String>> handleOverpaymentException(OverpaymentException ex) {
        log.warn("Overpayment attempted: {}", ex.getMessage());

        Map<String, String> response = new HashMap<>();
        response.put("error", ex.getMessage());
        response.put("code", "OVERPAYMENT_DETECTED");
        response.put("installment_id", ex.getInstallmentId().toString());
        response.put("paid_amount", ex.getPaidAmount().toString());
        response.put("outstanding_amount", ex.getOutstandingAmount().toString());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(DuplicatePaymentException.class)
    public ResponseEntity<Map<String, String>> handleDuplicatePaymentException(
            DuplicatePaymentException ex) {
        log.warn("Duplicate payment detected: {}", ex.getMessage());

        Map<String, String> response = new HashMap<>();
        response.put("error", ex.getMessage());
        response.put("code", "DUPLICATE_PAYMENT");
        response.put("receipt_number", ex.getReceiptNumber());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(PolicyNotFoundException.class)
    public ResponseEntity<Map<String, String>> handlePolicyNotFoundException(
            PolicyNotFoundException ex) {
        log.warn("Policy not found: {}", ex.getMessage());

        Map<String, String> response = new HashMap<>();
        response.put("error", ex.getMessage());
        response.put("code", "POLICY_NOT_FOUND");
        if (ex.getPolicyNumber() != null) {
            response.put("policy_number", ex.getPolicyNumber());
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(PaymentProcessingException.class)
    public ResponseEntity<Map<String, String>> handlePaymentProcessingException(
            PaymentProcessingException ex) {
        log.error("Payment processing error: {}", ex.getMessage());

        Map<String, String> response = new HashMap<>();
        response.put("error", ex.getMessage());
        response.put("code", ex.getErrorCode());
        if (ex.getInstallmentId() != null) {
            response.put("installment_id", ex.getInstallmentId().toString());
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(GracePeriodNotExpiredException.class)
    public ResponseEntity<Map<String, String>> handleGracePeriodNotExpiredException(
            GracePeriodNotExpiredException ex) {
        log.warn("Grace period not expired: {}", ex.getMessage());

        Map<String, String> response = new HashMap<>();
        response.put("error", ex.getMessage());
        response.put("code", "GRACE_PERIOD_NOT_EXPIRED");
        response.put("grace_period_end_date", ex.getGracePeriodEndDate().toString());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(PolicySearchException.class)
    public ResponseEntity<Map<String, String>> handlePolicySearchException(
            PolicySearchException ex) {
        log.error("Policy search error: {}", ex.getMessage());

        Map<String, String> response = new HashMap<>();
        response.put("error", ex.getMessage());
        response.put("code", ex.getErrorCode());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGeneralException(Exception ex) {
        log.error("General exception occurred: {}", ex.getMessage());

        Map<String, String> response = new HashMap<>();
        response.put("error", "Internal server error");
        response.put("message", ex.getMessage());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
