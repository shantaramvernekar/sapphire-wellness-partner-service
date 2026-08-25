package com.sapphire.wellness.controller;

import com.sapphire.wellness.dto.partner.PartnerStateTransitionRequest;
import com.sapphire.wellness.dto.request.PartnerCreateRequest;
import com.sapphire.wellness.dto.response.PartnerResponse;
import com.sapphire.wellness.service.PartnerManagementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST Controller for Partner management
 */
@RestController
@RequestMapping("/partners")
@RequiredArgsConstructor
@Slf4j
public class PartnerController {
    
    private final PartnerManagementService partnerManagementService;
    
    @PostMapping
    public ResponseEntity<PartnerResponse> createPartner(
            @Valid @RequestBody PartnerCreateRequest request) {
        log.info("Received request to create partner: {}", request.getSpec().getPartnerCode());
        PartnerResponse response = partnerManagementService.createPartner(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<PartnerResponse> getPartner(@PathVariable UUID id) {
        log.info("Received request to get partner: {}", id);
        PartnerResponse response = partnerManagementService.getPartner(id);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    public ResponseEntity<Page<PartnerResponse>> listPartners(Pageable pageable) {
        log.info("Received request to list partners");
        Page<PartnerResponse> response = partnerManagementService.listPartners(pageable);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<PartnerResponse> updatePartner(
            @PathVariable UUID id,
            @Valid @RequestBody PartnerCreateRequest request) {
        log.info("Received request to update partner: {}", id);
        PartnerResponse response = partnerManagementService.updatePartner(id, request);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Submit partner for verification
     * POST /partners/{id}/submit
     */
    @PostMapping("/{id}/submit")
    public ResponseEntity<PartnerResponse> submitPartner(
            @PathVariable UUID id,
            @Valid @RequestBody PartnerStateTransitionRequest request) {
        log.info("Received request to submit partner: {}", id);
        PartnerResponse response = partnerManagementService.submitPartner(id, request);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Verify partner after compliance checks
     * POST /partners/{id}/verify
     */
    @PostMapping("/{id}/verify")
    public ResponseEntity<PartnerResponse> verifyPartner(
            @PathVariable UUID id,
            @Valid @RequestBody PartnerStateTransitionRequest request) {
        log.info("Received request to verify partner: {}", id);
        PartnerResponse response = partnerManagementService.verifyPartner(id, request);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Activate partner for business operations
     * POST /partners/{id}/activate
     */
    @PostMapping("/{id}/activate")
    public ResponseEntity<PartnerResponse> activatePartner(
            @PathVariable UUID id,
            @Valid @RequestBody PartnerStateTransitionRequest request) {
        log.info("Received request to activate partner: {}", id);
        PartnerResponse response = partnerManagementService.activatePartner(id, request);
        return ResponseEntity.ok(response);
    }


    /**
     * Reject partner during verification
     * POST /partners/{id}/reject
     */
    @PostMapping("/{id}/reject")
    public ResponseEntity<PartnerResponse> rejectPartner(
            @PathVariable UUID id,
            @Valid @RequestBody PartnerStateTransitionRequest request) {
        log.info("Received request to reject partner: {}", id);
        PartnerResponse response = partnerManagementService.rejectPartner(id, request);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Suspend partner temporarily
     * POST /partners/{id}/suspend
     */
    @PostMapping("/{id}/suspend")
    public ResponseEntity<PartnerResponse> suspendPartner(
            @PathVariable UUID id,
            @Valid @RequestBody PartnerStateTransitionRequest request) {
        log.info("Received request to suspend partner: {}", id);
        PartnerResponse response = partnerManagementService.suspendPartner(id, request);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Terminate partner permanently
     * POST /partners/{id}/terminate
     */
    @PostMapping("/{id}/terminate")
    public ResponseEntity<PartnerResponse> terminatePartner(
            @PathVariable UUID id,
            @Valid @RequestBody PartnerStateTransitionRequest request) {
        log.info("Received request to terminate partner: {}", id);
        PartnerResponse response = partnerManagementService.terminatePartner(id, request);
        return ResponseEntity.ok(response);
    }
}

// Made with Bob
