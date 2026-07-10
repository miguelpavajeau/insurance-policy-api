package com.miguelpavajeau.insuranceapi.dto;

import com.miguelpavajeau.insuranceapi.model.ProductType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Payload to create or update a policy. The lifecycle {@code status} is not accepted here —
 * new policies start as QUOTED and status changes go through the dedicated status endpoint.
 */
@Getter
@Setter
@ToString
@NoArgsConstructor
public class PolicyRequest {

    @NotBlank(message = "policy number must not be empty")
    @Size(max = 50, message = "policy number must be at most 50 characters")
    private String policyNumber;

    @NotBlank(message = "policyholder name must not be empty")
    @Size(max = 150, message = "policyholder name must be at most 150 characters")
    private String policyholderName;

    @NotNull(message = "product type is required")
    private ProductType productType;

    @NotNull(message = "sum insured is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "sum insured must be positive")
    @Digits(integer = 13, fraction = 2, message = "sum insured must have at most 2 decimals")
    private BigDecimal sumInsured;

    @NotNull(message = "premium is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "premium must be positive")
    @Digits(integer = 13, fraction = 2, message = "premium must have at most 2 decimals")
    private BigDecimal premium;

    @NotBlank(message = "currency is required")
    @Size(min = 3, max = 3, message = "currency must be a 3-letter ISO code (e.g. MXN, USD)")
    private String currency;

    @NotNull(message = "effective date is required")
    private LocalDate effectiveDate;

    private LocalDate expiryDate;

}
