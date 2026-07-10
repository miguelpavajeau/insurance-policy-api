package com.miguelpavajeau.insuranceapi.service;

import com.miguelpavajeau.insuranceapi.dto.PolicyRequest;
import com.miguelpavajeau.insuranceapi.dto.PolicyResponse;
import com.miguelpavajeau.insuranceapi.exceptions.DuplicatePolicyNumberException;
import com.miguelpavajeau.insuranceapi.exceptions.PolicyNotFoundException;
import com.miguelpavajeau.insuranceapi.mapper.PolicyMapperImpl;
import com.miguelpavajeau.insuranceapi.model.Policy;
import com.miguelpavajeau.insuranceapi.model.PolicyStatus;
import com.miguelpavajeau.insuranceapi.model.ProductType;
import com.miguelpavajeau.insuranceapi.repository.PolicyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the policy business logic. The repository is mocked; the real
 * MapStruct mapper is used so the entity/DTO wiring is exercised too. No database.
 */
@ExtendWith(MockitoExtension.class)
class PolicyServiceImplTest {

    @Mock
    private PolicyRepository policyRepository;

    @Spy
    private PolicyMapperImpl policyMapper;

    @InjectMocks
    private PolicyServiceImpl policyService;

    private PolicyRequest request;

    @BeforeEach
    void setUp() {
        request = new PolicyRequest();
        request.setPolicyNumber("POL-0001");
        request.setPolicyholderName("Ana García");
        request.setProductType(ProductType.TERM_LIFE);
        request.setSumInsured(new BigDecimal("100000.00"));
        request.setPremium(new BigDecimal("1200.00"));
        request.setCurrency("MXN");
        request.setEffectiveDate(LocalDate.of(2026, 1, 1));
    }

    @Test
    void create_savesNewPolicyInQuotedStatus() {
        when(policyRepository.existsByPolicyNumber("POL-0001")).thenReturn(false);
        when(policyRepository.save(any(Policy.class))).thenAnswer(invocation -> invocation.getArgument(0));

        final PolicyResponse response = policyService.create(request);

        final ArgumentCaptor<Policy> captor = ArgumentCaptor.forClass(Policy.class);
        verify(policyRepository).save(captor.capture());

        assertThat(captor.getValue().getStatus()).isEqualTo(PolicyStatus.QUOTED);
        assertThat(captor.getValue().getPolicyNumber()).isEqualTo("POL-0001");
        assertThat(response.getStatus()).isEqualTo(PolicyStatus.QUOTED);
        assertThat(response.getPolicyholderName()).isEqualTo("Ana García");
    }

    @Test
    void create_rejectsDuplicatePolicyNumber() {
        when(policyRepository.existsByPolicyNumber("POL-0001")).thenReturn(true);

        assertThatThrownBy(() -> policyService.create(request))
                .isInstanceOf(DuplicatePolicyNumberException.class);

        verify(policyRepository, never()).save(any());
    }

    @Test
    void getById_throwsWhenMissing() {
        when(policyRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> policyService.getById(99L))
                .isInstanceOf(PolicyNotFoundException.class);
    }

    @Test
    void changeStatus_updatesLifecycleState() {
        final Policy existing = new Policy();
        existing.setId(1L);
        existing.setPolicyNumber("POL-0001");
        existing.setStatus(PolicyStatus.QUOTED);
        when(policyRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(policyRepository.save(any(Policy.class))).thenAnswer(invocation -> invocation.getArgument(0));

        final PolicyResponse response = policyService.changeStatus(1L, PolicyStatus.ISSUED);

        assertThat(response.getStatus()).isEqualTo(PolicyStatus.ISSUED);
    }

}
