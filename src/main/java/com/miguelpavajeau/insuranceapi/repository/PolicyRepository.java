package com.miguelpavajeau.insuranceapi.repository;

import com.miguelpavajeau.insuranceapi.model.Policy;
import com.miguelpavajeau.insuranceapi.model.PolicyStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PolicyRepository extends JpaRepository<Policy, Long> {

    boolean existsByPolicyNumber(String policyNumber);

    Page<Policy> findByStatus(PolicyStatus status, Pageable pageable);

}
