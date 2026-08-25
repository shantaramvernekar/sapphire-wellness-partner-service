package com.sapphire.wellness.controller;

import com.sapphire.wellness.dto.service.ServiceCreateRequest;
import com.sapphire.wellness.dto.service.ServiceResponse;
import com.sapphire.wellness.dto.service.ServiceStateTransitionRequest;
import com.sapphire.wellness.service.ServiceManagementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for service management operations
 */
@RestController
@RequestMapping("/partner-services")
@RequiredArgsConstructor
@Slf4j
public class ServiceController {

    private final ServiceManagementService serviceManagementService;

    /**
     * Create a new service for a partner
     * POST /partner-services/partners/{partnerId}/services
     */
    @PostMapping("/partners/{partnerId}/services")
    public ResponseEntity<ServiceResponse> createService(
            @PathVariable UUID partnerId,
            @Valid @RequestBody ServiceCreateRequest request) {
        log.info("=== SERVICE CREATION REQUEST RECEIVED ===");
        log.info("Partner ID: {}", partnerId);
        log.info("Service Code: {}", request.getSpec() != null ? request.getSpec().getServiceCode() : "null");
        log.info("Service Name: {}", request.getSpec() != null ? request.getSpec().getName() : "null");
        log.info("Request Body: {}", request);
        
        ServiceResponse response = serviceManagementService.createService(partnerId, request);
        
        log.info("=== SERVICE CREATED SUCCESSFULLY ===");
        log.info("Service ID: {}", response.getId());
        log.info("Service Status: {}", response.getStatus());
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);

    }

    /**
     * Get all services with pagination
     * GET /partner-services/services
     */
    @GetMapping("/services")
    public ResponseEntity<Page<ServiceResponse>> listAllServices(Pageable pageable) {
        log.info("Received request to list all services with pagination");
        Page<ServiceResponse> services = serviceManagementService.listAllServices(pageable);
        return ResponseEntity.ok(services);
    }

    /**
     * Get all services for a partner
     * GET /partner-services/partners/{partnerId}/services
     */
    @GetMapping("/partners/{partnerId}/services")
    public ResponseEntity<List<ServiceResponse>> getServicesByPartnerId(@PathVariable UUID partnerId) {
        log.info("Received request to fetch services for partner: {}", partnerId);
        List<ServiceResponse> services = serviceManagementService.getServicesByPartnerId(partnerId);
        return ResponseEntity.ok(services);
    }

    /**
     * Get service by ID
     * GET /partner-services/services/{serviceId}
     */
    @GetMapping("/services/{serviceId}")
    public ResponseEntity<ServiceResponse> getServiceById(@PathVariable UUID serviceId) {
        log.info("Received request to fetch service: {}", serviceId);
        ServiceResponse response = serviceManagementService.getServiceById(serviceId);
        return ResponseEntity.ok(response);
    }

    /**
     * Update service
     * PUT /partner-services/services/{serviceId}
     */
    @PutMapping("/services/{serviceId}")
    public ResponseEntity<ServiceResponse> updateService(
            @PathVariable UUID serviceId,
            @Valid @RequestBody ServiceCreateRequest request) {
        log.info("Received request to update service: {}", serviceId);
        ServiceResponse response = serviceManagementService.updateService(serviceId, request);
        return ResponseEntity.ok(response);
    }


    /**
     * Patch service - partial update (e.g., update only embedding)
     * PATCH /partner-services/services/{serviceId}
     */
    @PatchMapping("/services/{serviceId}")
    public ResponseEntity<ServiceResponse> patchService(
            @PathVariable UUID serviceId,
            @Valid @RequestBody ServiceCreateRequest request) {
        log.info("Received request to patch service: {}", serviceId);
        ServiceResponse response = serviceManagementService.patchService(serviceId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Activate service
     * POST /partner-services/services/{serviceId}/activate
     */
    @PostMapping("/services/{serviceId}/activate")
    public ResponseEntity<ServiceResponse> activateService(
            @PathVariable UUID serviceId,
            @Valid @RequestBody ServiceStateTransitionRequest request) {
        log.info("Received request to activate service: {}", serviceId);
        ServiceResponse response = serviceManagementService.activateService(serviceId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Pause service
     * POST /partner-services/services/{serviceId}/pause
     */
    @PostMapping("/services/{serviceId}/pause")
    public ResponseEntity<ServiceResponse> pauseService(
            @PathVariable UUID serviceId,
            @Valid @RequestBody ServiceStateTransitionRequest request) {
        log.info("Received request to pause service: {}", serviceId);
        ServiceResponse response = serviceManagementService.pauseService(serviceId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Retire service permanently
     * POST /partner-services/services/{serviceId}/retire
     */
    @PostMapping("/services/{serviceId}/retire")
    public ResponseEntity<ServiceResponse> retireService(
            @PathVariable UUID serviceId,
            @Valid @RequestBody ServiceStateTransitionRequest request) {
        log.info("Received request to retire service: {}", serviceId);
        ServiceResponse response = serviceManagementService.retireService(serviceId, request);
        return ResponseEntity.ok(response);
    }


    /**
     * Reject service during review
     * POST /partner-services/services/{serviceId}/reject
     */
    @PostMapping("/services/{serviceId}/reject")
    public ResponseEntity<ServiceResponse> rejectService(
            @PathVariable UUID serviceId,
            @Valid @RequestBody ServiceStateTransitionRequest request) {
        log.info("Received request to reject service: {}", serviceId);
        ServiceResponse response = serviceManagementService.rejectService(serviceId, request);
        return ResponseEntity.ok(response);
    }
}

// Made with Bob
