package com.healthdekho.service;

import com.healthdekho.dto.ProductDTO;
import com.healthdekho.entity.Policy;
import com.healthdekho.entity.Product;
import com.healthdekho.repository.PolicyRepository;
import com.healthdekho.repository.ProductRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private PolicyRepository policyRepository;

    @Transactional(readOnly = true)
    public List<ProductDTO> getAllProducts() {
        log.info("Fetching all products");

        List<Product> products = productRepository.findAll();

        log.info("Found {} products", products.size());

        return products.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProductDTO> getAvailableProductsForCustomer(Long customerId) {
        log.info("Fetching available products for customer ID: {}", customerId);

        // Get all products
        List<Product> allProducts = productRepository.findAll();

        // Get customer's existing policies
        List<Policy> customerPolicies = policyRepository.findByCustomer_CustomerId(customerId);

        // Extract product IDs already owned by customer
        Set<Long> ownedProductIds = customerPolicies.stream()
                .map(policy -> policy.getProduct().getProductId())
                .collect(Collectors.toSet());

        // Filter out owned products
        List<ProductDTO> availableProducts = allProducts.stream()
                .filter(product -> !ownedProductIds.contains(product.getProductId()))
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        log.info("Found {} available products for customer ID: {} (owned: {})",
                availableProducts.size(), customerId, ownedProductIds.size());

        return availableProducts;
    }

    @Transactional(readOnly = true)
    public ProductDTO getProductById(Long productId) {
        log.info("Fetching product with ID: {}", productId);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> {
                    log.error("Product not found with ID: {}", productId);
                    return new RuntimeException("Product not found");
                });

        return convertToDTO(product);
    }

    private ProductDTO convertToDTO(Product product) {
        return ProductDTO.builder()
                .productId(product.getProductId())
                .productCode(product.getProductCode())
                .policyName(product.getPolicyName())
                .policyType(product.getPolicyType())
                .policyTermYears(product.getPolicyTermYears())
                .sumInsured(product.getSumInsured())
                .premiumFrequency(product.getPremiumFrequency())
                .premiumAmount(product.getPremiumAmount())
                .minEntryAge(product.getMinEntryAge())
                .maxEntryAge(product.getMaxEntryAge())
                .active(product.getActive())
                .build();
    }
}
