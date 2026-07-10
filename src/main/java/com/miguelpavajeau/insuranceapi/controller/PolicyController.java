package com.miguelpavajeau.insuranceapi.controller;

import com.miguelpavajeau.insuranceapi.dto.PolicyRequest;
import com.miguelpavajeau.insuranceapi.dto.PolicyResponse;
import com.miguelpavajeau.insuranceapi.dto.UpdatePolicyStatusRequest;
import com.miguelpavajeau.insuranceapi.model.PolicyStatus;
import com.miguelpavajeau.insuranceapi.service.PolicyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/policies")
@RequiredArgsConstructor
@Tag(name = "Policies", description = "Insurance policy administration (lifecycle: quote, issue, activate, lapse, cancel)")
public class PolicyController {

    private final PolicyService policyService;

    @PostMapping
    @Operation(description = "Create a new policy. It starts its lifecycle in QUOTED status.")
    public ResponseEntity<PolicyResponse> create(@Valid @RequestBody PolicyRequest request) {

        final PolicyResponse created = policyService.create(request);

        return ResponseEntity.created(URI.create("/api/v1/policies/" + created.getId())).body(created);
    }

    @GetMapping("/{id}")
    @Operation(description = "Fetch a single policy by its id.")
    public ResponseEntity<PolicyResponse> getById(@PathVariable Long id) {

        return ResponseEntity.ok(policyService.getById(id));
    }

    @GetMapping
    @Operation(description = "List policies (paginated). Optionally filter by lifecycle status.")
    public ResponseEntity<Page<PolicyResponse>> list(
            @RequestParam(required = false) PolicyStatus status,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {

        return ResponseEntity.ok(policyService.list(status, pageable));
    }

    @PutMapping("/{id}")
    @Operation(description = "Update a policy's data. Lifecycle status is not changed here.")
    public ResponseEntity<PolicyResponse> update(@PathVariable Long id, @Valid @RequestBody PolicyRequest request) {

        return ResponseEntity.ok(policyService.update(id, request));
    }

    @PatchMapping("/{id}/status")
    @Operation(description = "Transition a policy to a new lifecycle status.")
    public ResponseEntity<PolicyResponse> changeStatus(
            @PathVariable Long id, @Valid @RequestBody UpdatePolicyStatusRequest request) {

        return ResponseEntity.ok(policyService.changeStatus(id, request.getStatus()));
    }

    @DeleteMapping("/{id}")
    @Operation(description = "Delete a policy.")
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        policyService.delete(id);

        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

}
