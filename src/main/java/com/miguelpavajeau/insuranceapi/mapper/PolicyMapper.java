package com.miguelpavajeau.insuranceapi.mapper;

import com.miguelpavajeau.insuranceapi.dto.PolicyRequest;
import com.miguelpavajeau.insuranceapi.dto.PolicyResponse;
import com.miguelpavajeau.insuranceapi.model.Policy;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

/**
 * MapStruct mapper between the Policy entity and its DTOs. Generated at compile time.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PolicyMapper {

    Policy toEntity(PolicyRequest request);

    PolicyResponse toResponse(Policy policy);

    /**
     * Copy the request fields onto an existing managed entity (id, status and audit
     * fields are preserved). Null request values do not overwrite existing data.
     */
    @org.mapstruct.BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(PolicyRequest request, @MappingTarget Policy policy);

}
