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
    private String productCode;
    private String policyName;
    private String policyType;
    private Integer policyTermYears;
    private BigDecimal sumInsured;
    private String premiumFrequency;
    private BigDecimal premiumAmount;
    private Integer minEntryAge;
    private Integer maxEntryAge;
    private Boolean active;
}
