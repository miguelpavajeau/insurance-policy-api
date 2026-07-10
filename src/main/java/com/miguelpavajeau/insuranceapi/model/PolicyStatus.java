package com.miguelpavajeau.insuranceapi.model;

/**
 * Lifecycle states of an insurance policy.
 * <p>
 * QUOTED -> ISSUED -> ACTIVE, from where it can end as LAPSED (unpaid premium)
 * or CANCELLED (terminated by the insurer or the policyholder).
 */
public enum PolicyStatus {

    QUOTED,
    ISSUED,
    ACTIVE,
    LAPSED,
    CANCELLED

}
