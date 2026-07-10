package com.miguelpavajeau.insuranceapi.service;

import com.miguelpavajeau.insuranceapi.dto.PolicyRequest;
import com.miguelpavajeau.insuranceapi.dto.PolicyResponse;
import com.miguelpavajeau.insuranceapi.model.PolicyStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PolicyService {

    PolicyResponse create(PolicyRequest request);

    PolicyResponse getById(Long id);

    Page<PolicyResponse> list(PolicyStatus status, Pageable pageable);

    PolicyResponse update(Long id, PolicyRequest request);

    PolicyResponse changeStatus(Long id, PolicyStatus status);

    void delete(Long id);

}
