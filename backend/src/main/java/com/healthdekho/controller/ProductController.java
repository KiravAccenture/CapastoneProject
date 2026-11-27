package com.healthdekho.controller;

import com.healthdekho.dto.ProductDTO;
import com.healthdekho.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@Slf4j
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping("/all")
    public ResponseEntity<List<ProductDTO>> getAllProducts() {
        log.info("Request received to fetch all products");

        try {
            List<ProductDTO> products = productService.getAllProducts();
            return ResponseEntity.ok(products);
        } catch (Exception ex) {
            log.error("Error fetching all products: {}", ex.getMessage());
            throw new RuntimeException("Error fetching products");
        }
    }

    @GetMapping("/available/{customerId}")
    public ResponseEntity<?> getAvailableProductsForCustomer(@PathVariable Long customerId) {
        log.info("Request received to fetch available products for customer ID: {}", customerId);

        try {
            List<ProductDTO> availableProducts = productService.getAvailableProductsForCustomer(customerId);

            if (availableProducts.isEmpty()) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "All products already purchased");
                return ResponseEntity.ok(response);
            }

            return ResponseEntity.ok(availableProducts);
        } catch (Exception ex) {
            log.error("Error fetching available products: {}", ex.getMessage());
            throw new RuntimeException("Error fetching available products");
        }
    }

    @GetMapping("/{productId}")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable Long productId) {
        log.info("Request received to fetch product with ID: {}", productId);

        try {
            ProductDTO product = productService.getProductById(productId);
            return ResponseEntity.ok(product);
        } catch (Exception ex) {
            log.error("Error fetching product: {}", ex.getMessage());
            throw new RuntimeException("Product not found");
        }
    }
}
