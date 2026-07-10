package com.miguelpavajeau.insuranceapi.exceptions;

/**
 * Thrown when a policy cannot be found by its identifier.
 */
public class PolicyNotFoundException extends RuntimeException {

    public PolicyNotFoundException(Long id) {
        super("Policy not found with id: " + id);
    }

}
