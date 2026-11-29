package com.healthdekho.service;

import com.healthdekho.dto.RecommendationFilterRecord;
import com.healthdekho.dto.RecommendationRequestRecord;
import com.healthdekho.dto.RecommendationResponseRecord;
import com.healthdekho.dto.ProductRecommendationRecord;
import com.healthdekho.entity.Customer;
import com.healthdekho.entity.Policy;
import com.healthdekho.entity.Product;
import com.healthdekho.exception.AiServiceUnavailableException;
import com.healthdekho.exception.IneligibleCustomerException;
import com.healthdekho.exception.RecommendationGenerationException;
import com.healthdekho.repository.CustomerRepository;
import com.healthdekho.repository.PolicyRepository;
import com.healthdekho.repository.ProductRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

import java.time.LocalDate;
import java.time.Period;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for generating personalized insurance recommendations using Spring AI.
 * Leverages ChatGPT to analyze customer profile and recommend suitable products.
 */
@Service
@Slf4j
public class AiRecommendationService {

    @Nullable
    @Autowired(required = false)
    private ChatModel chatModel;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private PolicyRepository policyRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${app.ai.recommendation.max-recommendations:10}")
    private int maxRecommendations;

    @Value("${spring.ai.bedrock.model:anthropic.claude-3-5-sonnet-20241022-v2:0}")
    private String aiModel;

    /**
     * Generate personalized recommendations for a customer using Spring AI.
     *
     * @param customerId ID of the customer
     * @param request Recommendation request with goals and preferences
     * @return RecommendationResponseRecord with AI-generated recommendations
     * @throws IneligibleCustomerException if customer has no eligible products
     * @throws AiServiceUnavailableException if AI service is unavailable
     * @throws RecommendationGenerationException if recommendation generation fails
     */
    @Transactional(readOnly = true)
    public RecommendationResponseRecord generateRecommendations(
            Long customerId,
            RecommendationRequestRecord request) {

        log.info("Generating recommendations for customer ID: {} with goal: {}",
                customerId, request.insuranceGoal());

        try {
            // Fetch customer
            Customer customer = customerRepository.findById(customerId)
                    .orElseThrow(() -> new RuntimeException("Customer not found"));

            // Build filter criteria
            RecommendationFilterRecord filter = buildFilterCriteria(customer);

            // Check eligibility
            if (filter.getAvailableProductCount() == 0) {
                log.warn("No eligible products for customer ID: {}", customerId);
                throw new IneligibleCustomerException(customerId,
                        "All available products already purchased or customer age outside eligibility range");
            }

            // Get available products
            List<Product> availableProducts = productRepository.findAll().stream()
                    .filter(p -> filter.isProductAvailable(p.getProductId()))
                    .filter(p -> p.getActive() != null && p.getActive())
                    .filter(p -> p.getMinEntryAge() <= filter.customerAge())
                    .filter(p -> p.getMaxEntryAge() >= filter.customerAge())
                    .toList();

            if (availableProducts.isEmpty()) {
                log.warn("No active products match eligibility criteria for customer ID: {}", customerId);
                throw new IneligibleCustomerException(customerId,
                        "No active products available within age eligibility range");
            }

            // Build comprehensive prompt
            String prompt = buildRecommendationPrompt(customer, availableProducts, request, filter);

            // Call Spring AI ChatClient
            String aiResponse = callAiService(prompt);

            // Parse AI response
            List<ProductRecommendationRecord> recommendations = parseAiResponse(aiResponse, availableProducts);

            // Limit to max recommendations
            List<ProductRecommendationRecord> limitedRecommendations = recommendations.stream()
                    .limit(maxRecommendations)
                    .sorted()
                    .collect(Collectors.toList());

            String analysisNotes = "Generated %d personalized recommendations based on %s using %s model"
                    .formatted(limitedRecommendations.size(), request.insuranceGoal(), aiModel);

            log.info("Successfully generated {} recommendations for customer ID: {}",
                    limitedRecommendations.size(), customerId);

            return RecommendationResponseRecord.ofSorted(limitedRecommendations, analysisNotes);

        } catch (IneligibleCustomerException | AiServiceUnavailableException e) {
            log.warn("Recommendation generation warning for customer ID: {}: {}",
                    customerId, e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Error generating recommendations for customer ID: {}", customerId, e);
            throw new RecommendationGenerationException(
                    "Failed to generate recommendations: " + e.getMessage(),
                    e,
                    "AI_GENERATION_FAILED"
            );
        }
    }

    /**
     * Build filter criteria for product eligibility
     */
    private RecommendationFilterRecord buildFilterCriteria(Customer customer) {
        int age = calculateCustomerAge(customer.getDateOfBirth());

        List<Policy> customerPolicies = policyRepository.findByCustomer(customer);
        Set<Long> excludedProductIds = customerPolicies.stream()
                .map(policy -> policy.getProduct().getProductId())
                .collect(Collectors.toSet());

        List<Long> allProductIds = productRepository.findAll().stream()
                .map(Product::getProductId)
                .collect(Collectors.toList());

        return new RecommendationFilterRecord(age, excludedProductIds, allProductIds);
    }

    /**
     * Calculate customer age from date of birth using Java Time API
     */
    private int calculateCustomerAge(LocalDate dateOfBirth) {
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }

    /**
     * Build comprehensive prompt for AI recommendation generation
     */
    private String buildRecommendationPrompt(
            Customer customer,
            List<Product> availableProducts,
            RecommendationRequestRecord request,
            RecommendationFilterRecord filter) {

        int customerAge = filter.customerAge();
        List<Policy> customerPolicies = policyRepository.findByCustomer(customer);

        StringBuilder promptBuilder = new StringBuilder();

        promptBuilder.append("You are an expert insurance advisor. Generate personalized insurance recommendations.\n\n");

        // Customer Profile
        promptBuilder.append("CUSTOMER PROFILE:\n");
        promptBuilder.append("- Name: ").append(customer.getCustomerName()).append("\n");
        promptBuilder.append("- Age: ").append(customerAge).append("\n");
        promptBuilder.append("- Email: ").append(customer.getEmail()).append("\n");
        promptBuilder.append("- Insurance Goal: ").append(request.insuranceGoal()).append("\n");

        if (request.insuranceTypePreference() != null) {
            promptBuilder.append("- Preferred Type: ").append(request.insuranceTypePreference()).append("\n");
        }

        if (request.preferredPolicyTermYears() != null) {
            promptBuilder.append("- Preferred Term: ").append(request.preferredPolicyTermYears()).append(" years\n");
        }

        // Existing Policies
        promptBuilder.append("\nEXISTING POLICIES:\n");
        if (customerPolicies.isEmpty()) {
            promptBuilder.append("- None (new customer)\n");
        } else {
            customerPolicies.forEach(p ->
                    promptBuilder.append("- ")
                            .append(p.getProduct().getPolicyName())
                            .append(" (").append(p.getProduct().getPolicyType()).append(")\n")
            );
        }

        // Available Products
        promptBuilder.append("\nAVAILABLE PRODUCTS:\n");
        availableProducts.forEach(p ->
                promptBuilder.append("- Product Code: ").append(p.getProductCode())
                        .append(", Name: ").append(p.getPolicyName())
                        .append(", Type: ").append(p.getPolicyType())
                        .append(", Term: ").append(p.getPolicyTermYears()).append(" years")
                        .append(", Sum Insured: ₹").append(p.getSumInsured())
                        .append(", Premium: ₹").append(p.getPremiumAmount())
                        .append("/").append(p.getPremiumFrequency()).append("\n")
        );

        // Task
        promptBuilder.append("\nTASK:\n");
        promptBuilder.append("Recommend 5-8 most suitable products from the available list that:\n");
        promptBuilder.append("1. Match the customer's insurance goals\n");
        promptBuilder.append("2. Complement existing coverage\n");
        promptBuilder.append("3. Are suitable for the customer's age\n");
        promptBuilder.append("4. Avoid duplicate coverage types unless recommended for added protection\n\n");

        // Response Format
        promptBuilder.append("RESPONSE FORMAT:\n");
        promptBuilder.append("Return ONLY a valid JSON array with this exact structure (no markdown, no extra text):\n");
        promptBuilder.append("[\n");
        promptBuilder.append("  {\n");
        promptBuilder.append("    \"product_code\": \"CODE\",\n");
        promptBuilder.append("    \"policy_name\": \"Name\",\n");
        promptBuilder.append("    \"policy_type\": \"Type\",\n");
        promptBuilder.append("    \"policy_term_years\": 10,\n");
        promptBuilder.append("    \"sum_insured\": 500000,\n");
        promptBuilder.append("    \"premium_frequency\": \"MONTHLY\",\n");
        promptBuilder.append("    \"premium_amount\": 1200,\n");
        promptBuilder.append("    \"recommendation_reason\": \"Why this is recommended\",\n");
        promptBuilder.append("    \"suitability_description\": \"How it suits the customer\"\n");
        promptBuilder.append("  }\n");
        promptBuilder.append("]\n");

        return promptBuilder.toString();
    }

    /**
     * Call Spring AI ChatModel to generate recommendations
     */
    private String callAiService(String promptText) {
        log.debug("Calling AI service with prompt length: {}", promptText.length());

        if (chatModel == null) {
            log.error("ChatModel not initialized. AWS credentials are not configured.");
            throw new AiServiceUnavailableException("AWS Bedrock",
                    "ChatModel not available. Please configure AWS credentials and ensure Bedrock model access is enabled.");
        }

        try {
            PromptTemplate promptTemplate = new PromptTemplate(promptText);
            Prompt prompt = promptTemplate.create();

            String response = chatModel.call(prompt).getResult().getOutput().getText();

            log.debug("AI service response length: {}", response.length());
            return response;

        } catch (IllegalArgumentException e) {
            log.error("AWS Bedrock credentials not configured or invalid", e);
            throw new AiServiceUnavailableException("AWS Bedrock",
                    "AWS credentials not configured. Configure AWS_REGION, AWS_ACCESS_KEY_ID, and AWS_SECRET_ACCESS_KEY", e);
        } catch (Exception e) {
            log.error("AI service call failed", e);
            throw new AiServiceUnavailableException("AWS Bedrock",
                    "Service unavailable: " + e.getMessage(), e);
        }
    }

    /**
     * Parse AI response and extract recommendations using pattern matching (Java 21)
     */
    private List<ProductRecommendationRecord> parseAiResponse(
            String aiResponse,
            List<Product> availableProducts) {

        log.debug("Parsing AI response");

        try {
            // Clean response - remove markdown code blocks if present
            String cleanResponse = aiResponse.replaceAll("```json\\n?", "")
                    .replaceAll("```\\n?", "")
                    .trim();

            // Parse JSON using Jackson
            JsonNode[] recommendations = objectMapper.readValue(cleanResponse, JsonNode[].class);

            // Map products by code for quick lookup
            Map<String, Product> productsByCode = availableProducts.stream()
                    .collect(Collectors.toMap(Product::getProductCode, p -> p));

            List<ProductRecommendationRecord> result = new ArrayList<>();

            for (JsonNode node : recommendations) {
                try {
                    String productCode = node.get("product_code").asText();
                    Product product = productsByCode.get(productCode);

                    // Check if product exists
                    if (product != null) {
                        ProductRecommendationRecord rec = new ProductRecommendationRecord(
                                product.getProductId(),
                                productCode,
                                node.get("policy_name").asText(),
                                node.get("policy_type").asText(),
                                node.get("policy_term_years").asInt(),
                                product.getSumInsured(),
                                node.get("premium_frequency").asText(),
                                product.getPremiumAmount(),
                                node.get("recommendation_reason").asText(),
                                node.get("suitability_description").asText()
                        );
                        result.add(rec);
                    }
                } catch (Exception e) {
                    log.warn("Failed to parse individual recommendation from AI response", e);
                    // Skip this recommendation and continue with next
                }
            }

            if (result.isEmpty()) {
                throw new RecommendationGenerationException(
                        "No valid recommendations could be parsed from AI response",
                        "PARSE_FAILED"
                );
            }

            log.info("Successfully parsed {} recommendations from AI response", result.size());
            return result;

        } catch (RecommendationGenerationException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error parsing AI response: {}", aiResponse, e);
            throw new RecommendationGenerationException(
                    "Failed to parse AI response: " + e.getMessage(),
                    e,
                    "JSON_PARSE_ERROR"
            );
        }
    }
}
