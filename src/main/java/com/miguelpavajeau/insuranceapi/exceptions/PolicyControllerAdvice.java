package com.miguelpavajeau.insuranceapi.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

/**
 * Translates policy domain exceptions into HTTP responses.
 */
@RestControllerAdvice
public class PolicyControllerAdvice {

    @ExceptionHandler(PolicyNotFoundException.class)
    public ResponseEntity<ApiExceptionResponse> handlePolicyNotFound(PolicyNotFoundException exception) {

        final ApiExceptionResponse response =
                new ApiExceptionResponse(exception.getMessage(), HttpStatus.NOT_FOUND, LocalDateTime.now());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(DuplicatePolicyNumberException.class)
    public ResponseEntity<ApiExceptionResponse> handleDuplicatePolicyNumber(DuplicatePolicyNumberException exception) {

        final ApiExceptionResponse response =
                new ApiExceptionResponse(exception.getMessage(), HttpStatus.CONFLICT, LocalDateTime.now());

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

}
