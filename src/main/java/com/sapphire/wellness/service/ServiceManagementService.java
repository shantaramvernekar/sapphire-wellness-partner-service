package com.sapphire.wellness.service;

import com.sapphire.wellness.dto.common.LinkDto;
import com.sapphire.wellness.dto.common.MetadataDto;
import com.sapphire.wellness.dto.service.ServiceCreateRequest;
import com.sapphire.wellness.dto.service.ServiceResponse;
import com.sapphire.wellness.dto.service.ServiceStateTransitionRequest;
import com.sapphire.wellness.entity.*;
import com.sapphire.wellness.enums.ContractStatus;
import com.sapphire.wellness.enums.ServiceStatus;
import com.sapphire.wellness.exception.DuplicateResourceException;
import com.sapphire.wellness.exception.ResourceNotFoundException;
import com.sapphire.wellness.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service class for managing partner services
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ServiceManagementService {

    private final PartnerServiceRepository partnerServiceRepository;
    private final PartnerRepository partnerRepository;
    private final ServicePricingRepository servicePricingRepository;
    private final ServiceAvailabilityRepository serviceAvailabilityRepository;
    private final ServiceContractRepository serviceContractRepository;

    /**
     * Create a new service for a partner
     */
    @Transactional
    public ServiceResponse createService(UUID partnerId, ServiceCreateRequest request) {
        log.info("Creating service for partner: {}", partnerId);

        // Validate spec is provided for creation
        if (request.getSpec() == null) {
            throw new IllegalArgumentException("Spec is required for service creation");
        }

        // Verify partner exists
        Partner partner = partnerRepository.findById(partnerId)
                .orElseThrow(() -> new ResourceNotFoundException("Partner not found with id: " + partnerId));

        // Check for duplicate service code
        if (partnerServiceRepository.existsByPartnerIdAndServiceCode(partnerId, request.getSpec().getServiceCode())) {
            throw new DuplicateResourceException("Service with code " + request.getSpec().getServiceCode() +
                    " already exists for this partner");
        }

        // Validate embedding if provided
        if (request.getEmbedding() != null) {
            validateEmbedding(request.getEmbedding());
        }

        // Convert links from DTO to Map
        List<Map<String, String>> links = null;
        if (request.getMetadata() != null && request.getMetadata().getLinks() != null) {
            links = request.getMetadata().getLinks().stream()
                    .map(link -> {
                        Map<String, String> linkMap = new HashMap<>();
                        linkMap.put("rel", link.getRel());
                        linkMap.put("href", link.getHref());
                        return linkMap;
                    })
                    .collect(Collectors.toList());
        }

        // Create service entity
        PartnerService service = PartnerService.builder()
                .partner(partner)
                .serviceCode(request.getSpec().getServiceCode())
                .name(request.getSpec().getName())
                .category(request.getSpec().getCategory())
                .serviceType(request.getSpec().getServiceType())
                .description(request.getSpec().getDescription())
                .status(ServiceStatus.DRAFT)
                .labels(request.getMetadata() != null ? request.getMetadata().getLabels() : null)
                .annotations(request.getMetadata() != null ? request.getMetadata().getAnnotations() : null)
                .tags(request.getMetadata() != null ? request.getMetadata().getTags() : null)
                .links(links)
                .embedding(request.getEmbedding())
                .createdBy(request.getUserId())
                .updatedBy(request.getUserId())
                .build();

        service = partnerServiceRepository.save(service);
        log.info("Service created with id: {}", service.getId());

        // Save pricing information
        if (request.getPricing() != null && !request.getPricing().isEmpty()) {
            final PartnerService finalService = service;
            List<ServicePricing> pricingList = request.getPricing().stream()
                    .map(pricingDto -> ServicePricing.builder()
                            .service(finalService)
                            .pricingModel(pricingDto.getPricingModel())
                            .currency(pricingDto.getCurrency())
                            .amount(pricingDto.getAmount())
                            .billingCycle(pricingDto.getBillingCycle())
                            .build())
                    .collect(Collectors.toList());
            servicePricingRepository.saveAll(pricingList);
            log.info("Saved {} pricing records", pricingList.size());
        }

        // Save availability information
        if (request.getAvailability() != null && !request.getAvailability().isEmpty()) {
            final PartnerService finalService = service;
            List<ServiceAvailability> availabilityList = request.getAvailability().stream()
                    .map(availDto -> ServiceAvailability.builder()
                            .service(finalService)
                            .country(availDto.getCountry())
                            .city(availDto.getCity())
                            .platform(availDto.getPlatform())
                            .build())
                    .collect(Collectors.toList());
            serviceAvailabilityRepository.saveAll(availabilityList);
            log.info("Saved {} availability records", availabilityList.size());
        }

        // Save contract information
        if (request.getContract() != null) {
            ServiceContract contract = ServiceContract.builder()
                    .service(service)
                    .contractStart(request.getContract().getContractStart())
                    .contractEnd(request.getContract().getContractEnd())
                    .revenueShare(request.getContract().getRevenueShare())
                    .sla(request.getContract().getSla())
                    .status(ContractStatus.DRAFT)
                    .build();
            serviceContractRepository.save(contract);
            log.info("Saved contract for service");
        }

        return mapToResponse(service);
    }

    /**
     * Get service by ID
     */
    @Transactional(readOnly = true)
    public ServiceResponse getServiceById(UUID serviceId) {
        log.info("Fetching service with id: {}", serviceId);
        PartnerService service = partnerServiceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found with id: " + serviceId));
        return mapToResponse(service);
    }

    /**
     * Get all services with pagination
     */
    @Transactional(readOnly = true)
    public Page<ServiceResponse> listAllServices(Pageable pageable) {
        log.info("Fetching all services with pagination: page={}, size={}", 
                pageable.getPageNumber(), pageable.getPageSize());
        Page<PartnerService> servicesPage = partnerServiceRepository.findAll(pageable);
        return servicesPage.map(this::mapToResponse);
    }



    /**
     * Get all services for a partner
     */
    @Transactional(readOnly = true)
    public List<ServiceResponse> getServicesByPartnerId(UUID partnerId) {
        log.info("Fetching services for partner: {}", partnerId);
        
        // Verify partner exists
        if (!partnerRepository.existsById(partnerId)) {
            throw new ResourceNotFoundException("Partner not found with id: " + partnerId);
        }

        List<PartnerService> services = partnerServiceRepository.findByPartnerId(partnerId);
        return services.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Update service
     */
    @Transactional
    public ServiceResponse updateService(UUID serviceId, ServiceCreateRequest request) {
        log.info("Updating service with id: {}", serviceId);

        PartnerService service = partnerServiceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found with id: " + serviceId));

        // Validate embedding if provided
        if (request.getEmbedding() != null) {
            validateEmbedding(request.getEmbedding());
        }

        // Update service fields
        service.setName(request.getSpec().getName());
        service.setCategory(request.getSpec().getCategory());
        service.setServiceType(request.getSpec().getServiceType());
        service.setDescription(request.getSpec().getDescription());
        service.setEmbedding(request.getEmbedding());
        service.setUpdatedBy(request.getUserId());

        // Update metadata
        if (request.getMetadata() != null) {
            service.setLabels(request.getMetadata().getLabels());
            service.setAnnotations(request.getMetadata().getAnnotations());
            service.setTags(request.getMetadata().getTags());
            if (request.getMetadata().getLinks() != null) {
                List<Map<String, String>> updatedLinks = request.getMetadata().getLinks().stream()
                        .map(link -> {
                            Map<String, String> linkMap = new HashMap<>();
                            linkMap.put("rel", link.getRel());
                            linkMap.put("href", link.getHref());
                            return linkMap;
                        })
                        .collect(Collectors.toList());
                service.setLinks(updatedLinks);
            }
        }

        service = partnerServiceRepository.save(service);
        log.info("Service updated successfully");

        return mapToResponse(service);
    }


    /**
     * Patch service - partial update
     * Only updates fields that are provided in the request
     */
    @Transactional
    public ServiceResponse patchService(UUID serviceId, ServiceCreateRequest request) {
        log.info("Patching service with id: {}", serviceId);

        PartnerService service = partnerServiceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found with id: " + serviceId));

        // Validate embedding if provided
        if (request.getEmbedding() != null) {
            validateEmbedding(request.getEmbedding());
            service.setEmbedding(request.getEmbedding());
            log.info("Updated embedding for service: {}", serviceId);
        }

        // Update spec fields only if spec is provided
        if (request.getSpec() != null) {
            if (request.getSpec().getName() != null) {
                service.setName(request.getSpec().getName());
            }
            if (request.getSpec().getCategory() != null) {
                service.setCategory(request.getSpec().getCategory());
            }
            if (request.getSpec().getServiceType() != null) {
                service.setServiceType(request.getSpec().getServiceType());
            }
            if (request.getSpec().getDescription() != null) {
                service.setDescription(request.getSpec().getDescription());
            }
        }

        // Update metadata if provided
        if (request.getMetadata() != null) {
            if (request.getMetadata().getLabels() != null) {
                service.setLabels(request.getMetadata().getLabels());
            }
            if (request.getMetadata().getAnnotations() != null) {
                service.setAnnotations(request.getMetadata().getAnnotations());
            }
            if (request.getMetadata().getTags() != null) {
                service.setTags(request.getMetadata().getTags());
            }
            if (request.getMetadata().getLinks() != null) {
                List<Map<String, String>> updatedLinks = request.getMetadata().getLinks().stream()
                        .map(link -> {
                            Map<String, String> linkMap = new HashMap<>();
                            linkMap.put("rel", link.getRel());
                            linkMap.put("href", link.getHref());
                            return linkMap;
                        })
                        .collect(Collectors.toList());
                service.setLinks(updatedLinks);
            }
        }

        service.setUpdatedBy(request.getUserId());
        service = partnerServiceRepository.save(service);
        log.info("Service patched successfully");

        return mapToResponse(service);
    }

    /**
     * Activate service
     * Transitions from DRAFT or REVIEW to ACTIVE
     */
    @Transactional
    public ServiceResponse activateService(UUID serviceId, ServiceStateTransitionRequest request) {
        log.info("Activating service {} by user {}", serviceId, request.getUserId());

        PartnerService service = partnerServiceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found with id: " + serviceId));

        if (service.getStatus() != ServiceStatus.DRAFT && service.getStatus() != ServiceStatus.REVIEW) {
            throw new IllegalStateException("Only DRAFT or REVIEW services can be activated. Current status: " + service.getStatus());
        }

        service.setStatus(ServiceStatus.ACTIVE);
        service.setUpdatedBy(request.getUserId());

        // Add activation details to annotations
        Map<String, Object> annotations = service.getAnnotations() != null ?
            new HashMap<>(service.getAnnotations()) : new HashMap<>();
        annotations.put("io.sapphire.service.activation.by", request.getUserId());
        annotations.put("io.sapphire.service.activation.timestamp", java.time.Instant.now().toString());
        if (request.getNotes() != null) {
            annotations.put("io.sapphire.service.activation.notes", request.getNotes());
        }
        service.setAnnotations(annotations);

        service = partnerServiceRepository.save(service);
        log.info("Service activated successfully");
        
        return mapToResponse(service);
    }

    /**
     * Pause service temporarily
     * Transitions from ACTIVE to PAUSED
     */
    @Transactional
    public ServiceResponse pauseService(UUID serviceId, ServiceStateTransitionRequest request) {
        log.info("Pausing service {} by user {}", serviceId, request.getUserId());

        PartnerService service = partnerServiceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found with id: " + serviceId));

        if (service.getStatus() != ServiceStatus.ACTIVE) {
            throw new IllegalStateException("Only ACTIVE services can be paused. Current status: " + service.getStatus());
        }

        service.setStatus(ServiceStatus.PAUSED);
        service.setUpdatedBy(request.getUserId());

        // Add pause details to annotations
        Map<String, Object> annotations = service.getAnnotations() != null ?
            new HashMap<>(service.getAnnotations()) : new HashMap<>();
        annotations.put("io.sapphire.service.pause.by", request.getUserId());
        annotations.put("io.sapphire.service.pause.timestamp", java.time.Instant.now().toString());
        annotations.put("io.sapphire.service.pause.reason", request.getReason() != null ? request.getReason() : "Not specified");
        if (request.getNotes() != null) {
            annotations.put("io.sapphire.service.pause.notes", request.getNotes());
        }
        service.setAnnotations(annotations);

        service = partnerServiceRepository.save(service);
        log.info("Service paused successfully");
        
        return mapToResponse(service);
    }

    /**
     * Retire service permanently
     * Transitions from ACTIVE or PAUSED to RETIRED
     */
    @Transactional
    public ServiceResponse retireService(UUID serviceId, ServiceStateTransitionRequest request) {
        log.info("Retiring service {} by user {}", serviceId, request.getUserId());

        PartnerService service = partnerServiceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found with id: " + serviceId));

        if (service.getStatus() != ServiceStatus.ACTIVE && service.getStatus() != ServiceStatus.PAUSED) {
            throw new IllegalStateException("Only ACTIVE or PAUSED services can be retired. Current status: " + service.getStatus());
        }

        service.setStatus(ServiceStatus.RETIRED);
        service.setUpdatedBy(request.getUserId());

        // Add retirement details to annotations
        Map<String, Object> annotations = service.getAnnotations() != null ?
            new HashMap<>(service.getAnnotations()) : new HashMap<>();
        annotations.put("io.sapphire.service.retirement.by", request.getUserId());
        annotations.put("io.sapphire.service.retirement.timestamp", java.time.Instant.now().toString());
        annotations.put("io.sapphire.service.retirement.reason", request.getReason() != null ? request.getReason() : "Not specified");
        if (request.getNotes() != null) {
            annotations.put("io.sapphire.service.retirement.notes", request.getNotes());
        }
        service.setAnnotations(annotations);

        service = partnerServiceRepository.save(service);
        log.info("Service retired successfully");
        
        return mapToResponse(service);
    }

    /**
     * Reject service during review
     * Transitions from DRAFT or REVIEW to REJECTED
     */
    @Transactional
    public ServiceResponse rejectService(UUID serviceId, ServiceStateTransitionRequest request) {
        log.info("Rejecting service {} by user {}", serviceId, request.getUserId());

        PartnerService service = partnerServiceRepository.findById(serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Service not found with id: " + serviceId));

        if (service.getStatus() != ServiceStatus.DRAFT && service.getStatus() != ServiceStatus.REVIEW) {
            throw new IllegalStateException("Only DRAFT or REVIEW services can be rejected. Current status: " + service.getStatus());
        }

        service.setStatus(ServiceStatus.REJECTED);
        service.setUpdatedBy(request.getUserId());

        // Add rejection details to annotations
        Map<String, Object> annotations = service.getAnnotations() != null ?
                new HashMap<>(service.getAnnotations()) : new HashMap<>();
        annotations.put("io.sapphire.service.rejection.by", request.getUserId());
        annotations.put("io.sapphire.service.rejection.timestamp", java.time.Instant.now().toString());
        annotations.put("io.sapphire.service.rejection.reason", request.getReason() != null ? request.getReason() : "Not specified");
        if (request.getNotes() != null) {
            annotations.put("io.sapphire.service.rejection.notes", request.getNotes());
        }
        service.setAnnotations(annotations);

        service = partnerServiceRepository.save(service);
        log.info("Service rejected successfully");

        return mapToResponse(service);
    }

    /**
     * Map entity to response DTO
     */
    private ServiceResponse mapToResponse(PartnerService service) {
        // Fetch pricing
        List<ServiceResponse.PricingDto> pricing = servicePricingRepository.findByServiceId(service.getId())
                .stream()
                .map(p -> ServiceResponse.PricingDto.builder()
                        .id(p.getId())
                        .pricingModel(p.getPricingModel())
                        .currency(p.getCurrency())
                        .amount(p.getAmount())
                        .billingCycle(p.getBillingCycle())
                        .build())
                .collect(Collectors.toList());

        // Fetch availability
        List<ServiceResponse.AvailabilityDto> availability = serviceAvailabilityRepository.findByServiceId(service.getId())
                .stream()
                .map(a -> ServiceResponse.AvailabilityDto.builder()
                        .id(a.getId())
                        .country(a.getCountry())
                        .city(a.getCity())
                        .platform(a.getPlatform())
                        .build())
                .collect(Collectors.toList());

        // Fetch contract
        ServiceResponse.ContractDto contractDto = null;
        List<ServiceContract> contracts = serviceContractRepository.findByServiceId(service.getId());
        if (!contracts.isEmpty()) {
            ServiceContract contract = contracts.get(0); // Get the first/active contract
            contractDto = ServiceResponse.ContractDto.builder()
                    .id(contract.getId())
                    .contractStart(contract.getContractStart())
                    .contractEnd(contract.getContractEnd())
                    .revenueShare(contract.getRevenueShare())
                    .sla(contract.getSla())
                    .status(contract.getStatus())
                    .build();
        }

        return ServiceResponse.builder()
                .id(service.getId())
                .partnerId(service.getPartner().getId())
                .status(service.getStatus())
                .spec(ServiceResponse.ServiceSpecDto.builder()
                        .serviceCode(service.getServiceCode())
                        .name(service.getName())
                        .category(service.getCategory())
                        .serviceType(service.getServiceType())
                        .description(service.getDescription())
                        .build())
                .metadata(buildMetadataDto(service))
                .pricing(pricing)
                .availability(availability)
                .contract(contractDto)
                .createdAt(service.getCreatedAt())
                .updatedAt(service.getUpdatedAt())
                .build();
    }

    /**
     * Validate embedding vector dimensions
     * Must be exactly 1024 dimensions as per database schema
     */
    private void validateEmbedding(List<Double> embedding) {
        if (embedding == null) {
            return;
        }

        if (embedding.isEmpty()) {
            throw new IllegalArgumentException("Embedding vector cannot be empty");
        }

        if (embedding.size() != 1536) {
            throw new IllegalArgumentException(
                    "Embedding vector must have exactly 1536 dimensions, but got " + embedding.size()
            );
        }

        // Validate that all values are valid numbers (not NaN or Infinity)
        for (int i = 0; i < embedding.size(); i++) {
            Double value = embedding.get(i);
            if (value == null || !Double.isFinite(value)) {
                throw new IllegalArgumentException(
                        "Embedding vector contains invalid value at index " + i + ": " + value
                );
            }
        }

        log.debug("Embedding validation passed: {} dimensions", embedding.size());
    }

    /**
     * Build metadata DTO from service entity
     */
    private MetadataDto buildMetadataDto(PartnerService service) {
        List<LinkDto> linkDtos = null;
        if (service.getLinks() != null) {
            linkDtos = service.getLinks().stream()
                    .map(link -> LinkDto.builder()
                            .rel(link.get("rel"))
                            .href(link.get("href"))
                            .build())
                    .collect(Collectors.toList());
        }
        
        return MetadataDto.builder()
                .labels(service.getLabels())
                .annotations(service.getAnnotations())
                .tags(service.getTags())
                .links(linkDtos)
                .build();
    }
}
