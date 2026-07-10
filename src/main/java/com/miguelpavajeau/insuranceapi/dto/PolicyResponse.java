package com.miguelpavajeau.insuranceapi.dto;

import com.miguelpavajeau.insuranceapi.model.PolicyStatus;
import com.miguelpavajeau.insuranceapi.model.ProductType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Policy representation returned by the API.
 */
@Getter
@Setter
@NoArgsConstructor
public class PolicyResponse {

    private Long id;
    private String policyNumber;
    private String policyholderName;
    private ProductType productType;
    private BigDecimal sumInsured;
    private BigDecimal premium;
    private String currency;
    private PolicyStatus status;
    private LocalDate effectiveDate;
    private LocalDate expiryDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
