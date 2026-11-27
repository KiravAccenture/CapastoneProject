package com.healthdekho.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDTO {

    private Long productId;
    private String productName;
    private String productType;
    private String description;
    private BigDecimal basePrice;

    // Premium details for policy registration
    private String premiumFrequency;
    private BigDecimal premiumAmount;
    private Integer policyTerm;
    private BigDecimal sumInsured;
}
