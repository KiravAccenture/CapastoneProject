package com.healthdekho.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "insurance_products")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long productId;

    @Column(nullable = false, unique = true, length = 30)
    private String productCode;

    @Column(nullable = false, length = 150)
    private String policyName;

    @Column(nullable = false, length = 50)
    private String policyType;

    @Column(nullable = false)
    private Integer policyTermYears;

    @Column(nullable = false)
    private BigDecimal sumInsured;

    @Column(nullable = false, length = 20)
    private String premiumFrequency;

    @Column(nullable = false)
    private BigDecimal premiumAmount;

    @Column(nullable = false)
    private Integer minEntryAge;

    @Column(nullable = false)
    private Integer maxEntryAge;

    @Column(nullable = false)
    private Boolean active;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (minEntryAge == null) minEntryAge = 18;
        if (maxEntryAge == null) maxEntryAge = 65;
        if (active == null) active = true;
    }
}
