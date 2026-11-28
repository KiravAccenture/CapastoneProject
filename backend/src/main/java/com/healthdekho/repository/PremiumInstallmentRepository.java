package com.healthdekho.repository;

import com.healthdekho.entity.PremiumInstallment;
import com.healthdekho.entity.Policy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface PremiumInstallmentRepository extends JpaRepository<PremiumInstallment, Long> {

    List<PremiumInstallment> findByPolicy(Policy policy);

    List<PremiumInstallment> findByPaymentStatus(String status);

    List<PremiumInstallment> findByDueDateBefore(LocalDate date);

    List<PremiumInstallment> findByPolicy_PolicyId(Long policyId);
}
