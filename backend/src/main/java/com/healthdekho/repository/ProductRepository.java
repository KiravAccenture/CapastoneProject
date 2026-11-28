package com.healthdekho.repository;

import com.healthdekho.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByPolicyTypeOrderByPolicyName(String policyType);

    List<Product> findByActive(Boolean active);

    Optional<Product> findByProductCode(String productCode);
}
