package com.healthdekho.repository;

import com.healthdekho.entity.InsuranceClaim;
import com.healthdekho.entity.Policy;
import com.healthdekho.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface InsuranceClaimRepository extends JpaRepository<InsuranceClaim, Long> {

    List<InsuranceClaim> findByPolicy(Policy policy);

    List<InsuranceClaim> findByCustomer(Customer customer);

    List<InsuranceClaim> findByClaimStatus(String status);

    List<InsuranceClaim> findByClaimDateBetween(LocalDate startDate, LocalDate endDate);

    Optional<InsuranceClaim> findByClaimNumber(String claimNumber);

    List<InsuranceClaim> findByPolicy_PolicyId(Long policyId);

    List<InsuranceClaim> findByCustomer_CustomerId(Long customerId);
}
