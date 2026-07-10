package com.miguelpavajeau.insuranceapi.exceptions;

/**
 * Thrown when creating a policy whose policy number already exists.
 */
public class DuplicatePolicyNumberException extends RuntimeException {

    public DuplicatePolicyNumberException(String policyNumber) {
        super("A policy already exists with policy number: " + policyNumber);
    }

}
