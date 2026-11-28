package com.healthdekho.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PolicyRecommendationDTO {

    private Long recommendationId;
    private Long customerId;
    private Long productId;
    private String customerGoal;
    private Integer customerAge;
    private String recommendationReason;
    private String suitabilityDescription;
    private String aiModel;
}
