package com.healthdekho.repository;

import com.healthdekho.entity.PolicyRecommendation;
import com.healthdekho.entity.Customer;
import com.healthdekho.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PolicyRecommendationRepository extends JpaRepository<PolicyRecommendation, Long> {

    List<PolicyRecommendation> findByCustomer(Customer customer);

    List<PolicyRecommendation> findByProduct(Product product);

    Optional<PolicyRecommendation> findByCustomerAndProduct(Customer customer, Product product);

    List<PolicyRecommendation> findByCustomer_CustomerId(Long customerId);

    List<PolicyRecommendation> findByProduct_ProductId(Long productId);
}
