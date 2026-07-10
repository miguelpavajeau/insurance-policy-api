package com.miguelpavajeau.insuranceapi.service;

import com.miguelpavajeau.insuranceapi.dto.PolicyRequest;
import com.miguelpavajeau.insuranceapi.dto.PolicyResponse;
import com.miguelpavajeau.insuranceapi.exceptions.DuplicatePolicyNumberException;
import com.miguelpavajeau.insuranceapi.exceptions.PolicyNotFoundException;
import com.miguelpavajeau.insuranceapi.mapper.PolicyMapper;
import com.miguelpavajeau.insuranceapi.model.Policy;
import com.miguelpavajeau.insuranceapi.model.PolicyStatus;
import com.miguelpavajeau.insuranceapi.repository.PolicyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PolicyServiceImpl implements PolicyService {

    private final PolicyRepository policyRepository;

    private final PolicyMapper policyMapper;

    @Override
    @Transactional
    public PolicyResponse create(PolicyRequest request) {

        if (policyRepository.existsByPolicyNumber(request.getPolicyNumber())) {
            throw new DuplicatePolicyNumberException(request.getPolicyNumber());
        }

        final Policy policy = policyMapper.toEntity(request);
        // New policies always start their lifecycle as QUOTED.
        policy.setStatus(PolicyStatus.QUOTED);

        final Policy saved = policyRepository.save(policy);

        return policyMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PolicyResponse getById(Long id) {

        return policyMapper.toResponse(findPolicyOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PolicyResponse> list(PolicyStatus status, Pageable pageable) {

        final Page<Policy> policies = (status == null)
                ? policyRepository.findAll(pageable)
                : policyRepository.findByStatus(status, pageable);

        return policies.map(policyMapper::toResponse);
    }

    @Override
    @Transactional
    public PolicyResponse update(Long id, PolicyRequest request) {

        final Policy policy = findPolicyOrThrow(id);

        // Guard the unique constraint when the policy number is being changed.
        if (!policy.getPolicyNumber().equals(request.getPolicyNumber())
                && policyRepository.existsByPolicyNumber(request.getPolicyNumber())) {
            throw new DuplicatePolicyNumberException(request.getPolicyNumber());
        }

        policyMapper.updateEntity(request, policy);

        return policyMapper.toResponse(policyRepository.save(policy));
    }

    @Override
    @Transactional
    public PolicyResponse changeStatus(Long id, PolicyStatus status) {

        final Policy policy = findPolicyOrThrow(id);
        policy.setStatus(status);

        return policyMapper.toResponse(policyRepository.save(policy));
    }

    @Override
    @Transactional
    public void delete(Long id) {

        final Policy policy = findPolicyOrThrow(id);
        policyRepository.delete(policy);
    }

    private Policy findPolicyOrThrow(Long id) {
        return policyRepository.findById(id).orElseThrow(() -> new PolicyNotFoundException(id));
    }

}
