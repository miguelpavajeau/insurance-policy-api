package com.miguelpavajeau.insuranceapi.dto;

import com.miguelpavajeau.insuranceapi.model.PolicyStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Payload to transition a policy to a new lifecycle status.
 */
@Getter
@Setter
@NoArgsConstructor
public class UpdatePolicyStatusRequest {

    @NotNull(message = "target status is required")
    private PolicyStatus status;

}
