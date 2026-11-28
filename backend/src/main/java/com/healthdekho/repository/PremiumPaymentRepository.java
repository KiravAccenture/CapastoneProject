package com.healthdekho.repository;

import com.healthdekho.entity.PremiumPayment;
import com.healthdekho.entity.PremiumInstallment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PremiumPaymentRepository extends JpaRepository<PremiumPayment, Long> {

    List<PremiumPayment> findByInstallment(PremiumInstallment installment);

    List<PremiumPayment> findByPaymentDateBetween(LocalDate startDate, LocalDate endDate);

    Optional<PremiumPayment> findByTransactionReference(String transactionReference);

    Optional<PremiumPayment> findByReceiptNumber(String receiptNumber);

    List<PremiumPayment> findByInstallment_InstallmentId(Long installmentId);
}
