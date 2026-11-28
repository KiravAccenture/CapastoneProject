package com.healthdekho.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PremiumPaymentDTO {

    private Long paymentId;
    private Long installmentId;
    private String receiptNumber;
    private LocalDate paymentDate;
    private BigDecimal premiumPaid;
    private BigDecimal penaltyPaid;
    private String paymentMethod;
    private String transactionReference;
}
