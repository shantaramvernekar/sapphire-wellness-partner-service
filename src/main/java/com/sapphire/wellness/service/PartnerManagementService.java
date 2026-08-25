package com.sapphire.wellness.service;

import com.sapphire.wellness.dto.common.LinkDto;
import com.sapphire.wellness.dto.partner.PartnerStateTransitionRequest;
import com.sapphire.wellness.dto.request.PartnerCreateRequest;
import com.sapphire.wellness.dto.response.PartnerResponse;
import com.sapphire.wellness.entity.Partner;
import com.sapphire.wellness.entity.PartnerAddress;
import com.sapphire.wellness.entity.PartnerKyc;
import com.sapphire.wellness.enums.PartnerStatus;
import com.sapphire.wellness.enums.PartnerType;
import com.sapphire.wellness.exception.DuplicateResourceException;
import com.sapphire.wellness.exception.ResourceNotFoundException;
import com.sapphire.wellness.repository.PartnerAddressRepository;
import com.sapphire.wellness.repository.PartnerKycRepository;
import com.sapphire.wellness.repository.PartnerRepository;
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
 * Service implementation for Partner management
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PartnerManagementService {
    
    private final PartnerRepository partnerRepository;
    private final PartnerAddressRepository partnerAddressRepository;
    private final PartnerKycRepository partnerKycRepository;
    
    @Transactional
    public PartnerResponse createPartner(PartnerCreateRequest request) {
        log.info("Creating partner with code: {}", request.getSpec().getPartnerCode());
        
        // Check for duplicate partner code
        if (partnerRepository.existsByPartnerCode(request.getSpec().getPartnerCode())) {
            throw new DuplicateResourceException(
                "Partner with code " + request.getSpec().getPartnerCode() + " already exists"
            );
        }
        
        // Create partner entity
        Partner partner = new Partner();
        partner.setPartnerCode(request.getSpec().getPartnerCode());
        partner.setName(request.getSpec().getName());
        partner.setPartnerType(PartnerType.valueOf(request.getSpec().getPartnerType()));
        partner.setStatus(PartnerStatus.DRAFT);
        partner.setCountry(request.getSpec().getCountry());
        partner.setTimezone(request.getSpec().getTimezone());
        partner.setContactEmail(request.getSpec().getContactEmail());
        partner.setContactPhone(request.getSpec().getContactPhone());
        partner.setCreatedBy(request.getUserId());
        partner.setUpdatedBy(request.getUserId());
        
        // Set metadata
        if (request.getMetadata() != null) {
            partner.setLabels(request.getMetadata().getLabels() != null ? 
                request.getMetadata().getLabels() : new HashMap<>());
            partner.setAnnotations(request.getMetadata().getAnnotations() != null ? 
                request.getMetadata().getAnnotations() : new HashMap<>());
            partner.setTags(request.getMetadata().getTags() != null ? 
                request.getMetadata().getTags() : List.of());
            
            // Convert LinkDto to Map
            if (request.getMetadata().getLinks() != null) {
                List<Map<String, String>> links = request.getMetadata().getLinks().stream()
                    .map(link -> {
                        Map<String, String> linkMap = new HashMap<>();
                        linkMap.put("rel", link.getRel());
                        linkMap.put("href", link.getHref());
                        return linkMap;
                    })
                    .collect(Collectors.toList());
                partner.setLinks(links);
            }
        }
        
        Partner savedPartner = partnerRepository.save(partner);
        log.info("Partner created successfully with ID: {}", savedPartner.getId());
        
        // Save addresses
        if (request.getAddresses() != null && !request.getAddresses().isEmpty()) {
            List<PartnerAddress> addresses = request.getAddresses().stream()
                .map(addressDto -> {
                    PartnerAddress address = new PartnerAddress();
                    address.setPartnerId(savedPartner.getId());
                    address.setAddressType(addressDto.getAddressType());
                    address.setLine1(addressDto.getLine1());
                    address.setLine2(addressDto.getLine2());
                    address.setCity(addressDto.getCity());
                    address.setState(addressDto.getState());
                    address.setCountry(addressDto.getCountry());
                    address.setPostalCode(addressDto.getPostalCode());
                    return address;
                })
                .collect(Collectors.toList());
            partnerAddressRepository.saveAll(addresses);
            log.info("Saved {} addresses for partner {}", addresses.size(), savedPartner.getId());
        }
        
        // Save KYC documents
        if (request.getKycDocuments() != null && !request.getKycDocuments().isEmpty()) {
            List<PartnerKyc> kycDocuments = request.getKycDocuments().stream()
                .map(kycDto -> {
                    PartnerKyc kyc = new PartnerKyc();
                    kyc.setPartnerId(savedPartner.getId());
                    kyc.setDocumentType(kycDto.getDocumentType());
                    kyc.setDocumentNumber(kycDto.getDocumentNumber());
                    kyc.setDocumentUrl(kycDto.getDocumentUrl());
                    kyc.setVerificationStatus("PENDING");
                    return kyc;
                })
                .collect(Collectors.toList());
            partnerKycRepository.saveAll(kycDocuments);
            log.info("Saved {} KYC documents for partner {}", kycDocuments.size(), savedPartner.getId());
        }
        
        return mapToResponse(savedPartner);
    }
    
    @Transactional(readOnly = true)
    public PartnerResponse getPartner(UUID id) {
        log.info("Fetching partner with ID: {}", id);
        Partner partner = partnerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Partner not found with ID: " + id));
        return mapToResponse(partner);
    }
    
    @Transactional(readOnly = true)
    public Page<PartnerResponse> listPartners(Pageable pageable) {
        log.info("Listing partners with pagination: {}", pageable);
        return partnerRepository.findAll(pageable)
            .map(this::mapToResponse);
    }
    
    @Transactional
    public PartnerResponse updatePartner(UUID id, PartnerCreateRequest request) {
        log.info("Updating partner with ID: {}", id);
        
        Partner partner = partnerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Partner not found with ID: " + id));
        
        // Update fields
        partner.setName(request.getSpec().getName());
        partner.setContactEmail(request.getSpec().getContactEmail());
        partner.setContactPhone(request.getSpec().getContactPhone());
        partner.setCountry(request.getSpec().getCountry());
        partner.setTimezone(request.getSpec().getTimezone());
        partner.setUpdatedBy(request.getUserId());
        
        // Update metadata
        if (request.getMetadata() != null) {
            partner.setLabels(request.getMetadata().getLabels());
            partner.setAnnotations(request.getMetadata().getAnnotations());
            partner.setTags(request.getMetadata().getTags());
            
            if (request.getMetadata().getLinks() != null) {
                List<Map<String, String>> links = request.getMetadata().getLinks().stream()
                    .map(link -> {
                        Map<String, String> linkMap = new HashMap<>();
                        linkMap.put("rel", link.getRel());
                        linkMap.put("href", link.getHref());
                        return linkMap;
                    })
                    .collect(Collectors.toList());
                partner.setLinks(links);
            }
        }
        
        Partner updatedPartner = partnerRepository.save(partner);
        log.info("Partner updated successfully with ID: {}", updatedPartner.getId());
        
        return mapToResponse(updatedPartner);
    }
    
    /**
     * Submit partner for verification
     * Transitions from DRAFT to SUBMITTED
     */
    @Transactional
    public PartnerResponse submitPartner(UUID id, PartnerStateTransitionRequest request) {
        log.info("Submitting partner {} for verification by user {}", id, request.getUserId());
        
        Partner partner = partnerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Partner not found with ID: " + id));
        
        if (partner.getStatus() != PartnerStatus.DRAFT) {
            throw new IllegalStateException("Only DRAFT partners can be submitted. Current status: " + partner.getStatus());
        }
        
        partner.setStatus(PartnerStatus.SUBMITTED);
        partner.setUpdatedBy(request.getUserId());
        
        // Add submission notes to annotations if provided
        if (request.getNotes() != null) {
            Map<String, Object> annotations = partner.getAnnotations() != null ?
                new HashMap<>(partner.getAnnotations()) : new HashMap<>();
            annotations.put("io.sapphire.partner.submission.notes", request.getNotes());
            annotations.put("io.sapphire.partner.submission.by", request.getUserId());
            partner.setAnnotations(annotations);
        }
        
        Partner updatedPartner = partnerRepository.save(partner);
        log.info("Partner {} submitted successfully", id);
        
        return mapToResponse(updatedPartner);
    }
    
    /**
     * Verify partner after compliance checks
     * Transitions from SUBMITTED to VERIFIED
     */
    @Transactional
    public PartnerResponse verifyPartner(UUID id, PartnerStateTransitionRequest request) {
        log.info("Verifying partner {} by user {}", id, request.getUserId());
        
        Partner partner = partnerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Partner not found with ID: " + id));
        
        if (partner.getStatus() != PartnerStatus.SUBMITTED) {
            throw new IllegalStateException("Only SUBMITTED partners can be verified. Current status: " + partner.getStatus());
        }
        
        partner.setStatus(PartnerStatus.VERIFIED);
        partner.setUpdatedBy(request.getUserId());
        
        // Add verification details to annotations
        Map<String, Object> annotations = partner.getAnnotations() != null ?
            new HashMap<>(partner.getAnnotations()) : new HashMap<>();
        annotations.put("io.sapphire.partner.verification.by", request.getUserId());
        annotations.put("io.sapphire.partner.verification.timestamp", java.time.Instant.now().toString());
        if (request.getNotes() != null) {
            annotations.put("io.sapphire.partner.verification.notes", request.getNotes());
        }
        partner.setAnnotations(annotations);
        
        Partner updatedPartner = partnerRepository.save(partner);
        log.info("Partner {} verified successfully", id);
        
        return mapToResponse(updatedPartner);
    }
    
    /**
     * Activate partner for business operations
     * Transitions from DRAFT or VERIFIED to ACTIVE
     */
    @Transactional
    public PartnerResponse activatePartner(UUID id, PartnerStateTransitionRequest request) {
        log.info("Activating partner {} by user {}", id, request.getUserId());
        
        Partner partner = partnerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Partner not found with ID: " + id));
        
        if (partner.getStatus() != PartnerStatus.DRAFT && partner.getStatus() != PartnerStatus.VERIFIED) {
            throw new IllegalStateException("Only DRAFT or VERIFIED partners can be activated. Current status: " + partner.getStatus());
        }
        
        partner.setStatus(PartnerStatus.ACTIVE);
        partner.setOnboardingDate(java.time.LocalDateTime.now());
        partner.setUpdatedBy(request.getUserId());
        
        // Add activation details to annotations
        Map<String, Object> annotations = partner.getAnnotations() != null ?
            new HashMap<>(partner.getAnnotations()) : new HashMap<>();
        annotations.put("io.sapphire.partner.activation.by", request.getUserId());
        annotations.put("io.sapphire.partner.activation.timestamp", java.time.Instant.now().toString());
        if (request.getNotes() != null) {
            annotations.put("io.sapphire.partner.activation.notes", request.getNotes());
        }
        partner.setAnnotations(annotations);
        
        Partner updatedPartner = partnerRepository.save(partner);
        log.info("Partner {} activated successfully", id);
        
        return mapToResponse(updatedPartner);
    }
    
    /**
     * Suspend partner temporarily
     * Transitions from ACTIVE to SUSPENDED
     */
    @Transactional
    public PartnerResponse suspendPartner(UUID id, PartnerStateTransitionRequest request) {
        log.info("Suspending partner {} by user {}", id, request.getUserId());
        
        Partner partner = partnerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Partner not found with ID: " + id));
        
        if (partner.getStatus() != PartnerStatus.ACTIVE) {
            throw new IllegalStateException("Only ACTIVE partners can be suspended. Current status: " + partner.getStatus());
        }
        
        partner.setStatus(PartnerStatus.SUSPENDED);
        partner.setUpdatedBy(request.getUserId());
        
        // Add suspension details to annotations
        Map<String, Object> annotations = partner.getAnnotations() != null ?
            new HashMap<>(partner.getAnnotations()) : new HashMap<>();
        annotations.put("io.sapphire.partner.suspension.by", request.getUserId());
        annotations.put("io.sapphire.partner.suspension.timestamp", java.time.Instant.now().toString());
        annotations.put("io.sapphire.partner.suspension.reason", request.getReason() != null ? request.getReason() : "Not specified");
        if (request.getNotes() != null) {
            annotations.put("io.sapphire.partner.suspension.notes", request.getNotes());
        }
        partner.setAnnotations(annotations);
        
        Partner updatedPartner = partnerRepository.save(partner);
        log.info("Partner {} suspended successfully", id);
        
        return mapToResponse(updatedPartner);
    }
    
    /**
     * Terminate partner permanently
     * Transitions from ACTIVE or SUSPENDED to TERMINATED
     */
    @Transactional
    public PartnerResponse terminatePartner(UUID id, PartnerStateTransitionRequest request) {
        log.info("Terminating partner {} by user {}", id, request.getUserId());
        
        Partner partner = partnerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Partner not found with ID: " + id));
        
        if (partner.getStatus() != PartnerStatus.ACTIVE && partner.getStatus() != PartnerStatus.SUSPENDED) {
            throw new IllegalStateException("Only ACTIVE or SUSPENDED partners can be terminated. Current status: " + partner.getStatus());
        }
        
        partner.setStatus(PartnerStatus.TERMINATED);
        partner.setUpdatedBy(request.getUserId());
        
        // Add termination details to annotations
        Map<String, Object> annotations = partner.getAnnotations() != null ?
            new HashMap<>(partner.getAnnotations()) : new HashMap<>();
        annotations.put("io.sapphire.partner.termination.by", request.getUserId());
        annotations.put("io.sapphire.partner.termination.timestamp", java.time.Instant.now().toString());
        annotations.put("io.sapphire.partner.termination.reason", request.getReason() != null ? request.getReason() : "Not specified");
        if (request.getNotes() != null) {
            annotations.put("io.sapphire.partner.termination.notes", request.getNotes());
        }
        partner.setAnnotations(annotations);
        
        Partner updatedPartner = partnerRepository.save(partner);
        log.info("Partner {} terminated successfully", id);
        
        return mapToResponse(updatedPartner);
    }


    /**
     * Reject partner during verification
     * Transitions from DRAFT or SUBMITTED to REJECTED
     */
    @Transactional
    public PartnerResponse rejectPartner(UUID id, PartnerStateTransitionRequest request) {
        log.info("Rejecting partner {} by user {}", id, request.getUserId());
        
        Partner partner = partnerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Partner not found with ID: " + id));
        
        if (partner.getStatus() != PartnerStatus.DRAFT && partner.getStatus() != PartnerStatus.SUBMITTED) {
            throw new IllegalStateException("Only DRAFT or SUBMITTED partners can be rejected. Current status: " + partner.getStatus());
        }

        partner.setStatus(PartnerStatus.REJECTED);
        partner.setUpdatedBy(request.getUserId());

        // Add rejection details to annotations
        Map<String, Object> annotations = partner.getAnnotations() != null ?
                new HashMap<>(partner.getAnnotations()) : new HashMap<>();
        annotations.put("io.sapphire.partner.rejection.by", request.getUserId());
        annotations.put("io.sapphire.partner.rejection.timestamp", java.time.Instant.now().toString());
        annotations.put("io.sapphire.partner.rejection.reason", request.getReason() != null ? request.getReason() : "Not specified");
        if (request.getNotes() != null) {
            annotations.put("io.sapphire.partner.rejection.notes", request.getNotes());
        }
        partner.setAnnotations(annotations);

        Partner updatedPartner = partnerRepository.save(partner);
        log.info("Partner {} rejected successfully", id);

        return mapToResponse(updatedPartner);
    }
    
    private PartnerResponse mapToResponse(Partner partner) {
        PartnerResponse.PartnerSpecDto spec = PartnerResponse.PartnerSpecDto.builder()
            .partnerCode(partner.getPartnerCode())
            .name(partner.getName())
            .partnerType(partner.getPartnerType().name())
            .contactEmail(partner.getContactEmail())
            .contactPhone(partner.getContactPhone())
            .country(partner.getCountry())
            .timezone(partner.getTimezone())
            .build();
        
        // Map metadata
        com.sapphire.wellness.dto.common.MetadataDto metadata = new com.sapphire.wellness.dto.common.MetadataDto();
        metadata.setLabels(partner.getLabels() != null ? partner.getLabels() : new HashMap<>());
        metadata.setAnnotations(partner.getAnnotations() != null ? partner.getAnnotations() : new HashMap<>());
        metadata.setTags(partner.getTags() != null ? partner.getTags() : List.of());
        
        // Convert Map to LinkDto
        if (partner.getLinks() != null) {
            List<LinkDto> links = partner.getLinks().stream()
                .map(linkMap -> new LinkDto(linkMap.get("rel"), linkMap.get("href")))
                .collect(Collectors.toList());
            metadata.setLinks(links);
        }
        
        // Fetch and map addresses
        List<PartnerResponse.AddressDto> addresses = partnerAddressRepository.findByPartnerId(partner.getId())
            .stream()
            .map(address -> PartnerResponse.AddressDto.builder()
                .id(address.getId())
                .addressType(address.getAddressType())
                .line1(address.getLine1())
                .line2(address.getLine2())
                .city(address.getCity())
                .state(address.getState())
                .country(address.getCountry())
                .postalCode(address.getPostalCode())
                .build())
            .collect(Collectors.toList());
        
        // Fetch and map KYC documents
        List<PartnerResponse.KycDto> kycDocuments = partnerKycRepository.findByPartnerId(partner.getId())
            .stream()
            .map(kyc -> PartnerResponse.KycDto.builder()
                .id(kyc.getId())
                .documentType(kyc.getDocumentType())
                .documentNumber(kyc.getDocumentNumber())
                .documentUrl(kyc.getDocumentUrl())
                .verificationStatus(kyc.getVerificationStatus())
                .verifiedAt(kyc.getVerifiedAt())
                .verifiedBy(kyc.getVerifiedBy())
                .build())
            .collect(Collectors.toList());
        
        return PartnerResponse.builder()
            .id(partner.getId())
            .status(partner.getStatus().name())
            .spec(spec)
            .metadata(metadata)
            .addresses(addresses)
            .kycDocuments(kycDocuments)
            .createdAt(partner.getCreatedAt())
            .updatedAt(partner.getUpdatedAt())
            .build();
    }
}

// Made with Bob
