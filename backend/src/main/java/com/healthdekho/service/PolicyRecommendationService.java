package com.healthdekho.service;

import com.healthdekho.dto.PolicyRecommendationDTO;
import com.healthdekho.dto.ProductRecommendationRecord;
import com.healthdekho.dto.RecommendationResponseRecord;
import com.healthdekho.entity.PolicyRecommendation;
import com.healthdekho.entity.Customer;
import com.healthdekho.entity.Product;
import com.healthdekho.repository.PolicyRecommendationRepository;
import com.healthdekho.repository.CustomerRepository;
import com.healthdekho.repository.ProductRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PolicyRecommendationService {

    @Autowired
    private PolicyRecommendationRepository recommendationRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ProductRepository productRepository;

    @Transactional(readOnly = true)
    public List<PolicyRecommendationDTO> getRecommendationsForCustomer(Long customerId) {
        log.info("Fetching recommendations for customer ID: {}", customerId);

        List<PolicyRecommendation> recommendations = recommendationRepository.findByCustomer_CustomerId(customerId);

        log.info("Found {} recommendations for customer ID: {}", recommendations.size(), customerId);

        return recommendations.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Persist AI-generated recommendations to database
     */
    @Transactional
    public void persistRecommendations(Long customerId, RecommendationResponseRecord response) {
        log.info("Persisting {} recommendations for customer ID: {}",
                response.totalRecommendations(), customerId);

        try {
            Customer customer = customerRepository.findById(customerId)
                    .orElseThrow(() -> new RuntimeException("Customer not found"));

            int customerAge = Period.between(customer.getDateOfBirth(), LocalDate.now()).getYears();

            for (ProductRecommendationRecord record : response.recommendations()) {
                Product product = productRepository.findById(record.productId())
                        .orElseThrow(() -> new RuntimeException("Product not found"));

                // Check if recommendation already exists (avoid duplicates)
                Optional<PolicyRecommendation> existing = recommendationRepository
                        .findByCustomerAndProduct(customer, product);

                if (existing.isPresent()) {
                    log.debug("Recommendation already exists for customer {} and product {}",
                            customerId, record.productId());
                    continue;
                }

                // Create new recommendation entity
                PolicyRecommendation recommendation = new PolicyRecommendation();
                recommendation.setCustomer(customer);
                recommendation.setProduct(product);
                recommendation.setCustomerGoal(response.analysisNotes());
                recommendation.setCustomerAge(customerAge);
                recommendation.setRecommendationReason(record.recommendationReason());
                recommendation.setSuitabilityDescription(record.suitabilityDescription());
                recommendation.setAiModel("OpenAI GPT-4");

                recommendationRepository.save(recommendation);
                log.debug("Persisted recommendation for product: {}", record.productCode());
            }

            log.info("Successfully persisted all recommendations for customer ID: {}", customerId);

        } catch (Exception e) {
            log.error("Error persisting recommendations for customer ID: {}", customerId, e);
            throw new RuntimeException("Failed to persist recommendations", e);
        }
    }

    /**
     * Get recommendation by ID
     */
    @Transactional(readOnly = true)
    public Optional<PolicyRecommendationDTO> getRecommendationById(Long recommendationId) {
        log.debug("Fetching recommendation ID: {}", recommendationId);

        return recommendationRepository.findById(recommendationId)
                .map(this::convertToDTO);
    }

    private PolicyRecommendationDTO convertToDTO(PolicyRecommendation recommendation) {
        return PolicyRecommendationDTO.builder()
                .recommendationId(recommendation.getRecommendationId())
                .customerId(recommendation.getCustomer().getCustomerId())
                .productId(recommendation.getProduct().getProductId())
                .customerGoal(recommendation.getCustomerGoal())
                .customerAge(recommendation.getCustomerAge())
                .recommendationReason(recommendation.getRecommendationReason())
                .suitabilityDescription(recommendation.getSuitabilityDescription())
                .aiModel(recommendation.getAiModel())
                .build();
    }
}
