package com.healthdekho.repository;

import com.healthdekho.entity.Policy;
import com.healthdekho.entity.Customer;
import com.healthdekho.entity.Product;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PolicyRepository extends JpaRepository<Policy, Long> {

    List<Policy> findByCustomer_CustomerId(Long customerId);

    List<Policy> findByPolicyStatus(String status);

    Optional<Policy> findByCustomerAndProduct(Customer customer, Product product);

    List<Policy> findByCustomer(Customer customer);

    // FR-4 and FR-5 search methods
    Optional<Policy> findByPolicyNumber(String policyNumber);

    List<Policy> findByCustomer_CustomerNameContainsIgnoreCase(String customerName, Pageable pageable);

    List<Policy> findByCustomer_DateOfBirth(LocalDate dateOfBirth, Pageable pageable);

    Optional<Policy> findByPolicyNumberAndCustomer_DateOfBirth(String policyNumber, LocalDate dateOfBirth);
}
