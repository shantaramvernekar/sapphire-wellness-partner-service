package com.sapphire.wellness.service;

import com.sapphire.wellness.dto.subscription.SubscriptionRequest;
import com.sapphire.wellness.dto.subscription.SubscriptionResponse;
import com.sapphire.wellness.dto.subscription.UserSubscriptionsResponse;
import com.sapphire.wellness.entity.PartnerService;
import com.sapphire.wellness.entity.UserEntitlement;
import com.sapphire.wellness.enums.EntitlementStatus;
import com.sapphire.wellness.enums.ServiceStatus;
import com.sapphire.wellness.exception.DuplicateResourceException;
import com.sapphire.wellness.exception.ResourceNotFoundException;
import com.sapphire.wellness.repository.PartnerServiceRepository;
import com.sapphire.wellness.repository.UserEntitlementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service class for managing user subscriptions to services
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionService {
    
    private final UserEntitlementRepository entitlementRepository;
    private final PartnerServiceRepository serviceRepository;
    
    /**
     * Subscribe user to a service
     */
    @Transactional
    public SubscriptionResponse subscribe(String userId, SubscriptionRequest request) {
        log.info("User {} subscribing to service {}", userId, request.getServiceId());
        
        // Check if service exists and is active
        PartnerService service = serviceRepository.findById(request.getServiceId())
                .orElseThrow(() -> new ResourceNotFoundException("Service not found with ID: " + request.getServiceId()));
        
        if (service.getStatus() != ServiceStatus.ACTIVE) {
            throw new IllegalStateException("Cannot subscribe to inactive service. Service status: " + service.getStatus());
        }
        
        // Check if subscription already exists (upsert logic)
        UserEntitlement entitlement = entitlementRepository.findByUserIdAndServiceId(userId, request.getServiceId())
                .map(existing -> {
                    // If ACTIVE, throw error
                    if (existing.getEntitlementStatus() == EntitlementStatus.ACTIVE) {
                        throw new DuplicateResourceException("User already has an active subscription to this service");
                    }
                    
                    // If CANCELLED, EXPIRED, or SUSPENDED - update the existing record
                    log.info("Found existing {} subscription for user {} to service {}. Updating to ACTIVE.",
                            existing.getEntitlementStatus(), userId, request.getServiceId());
                    
                    existing.setEntitlementStatus(EntitlementStatus.ACTIVE);
                    existing.setStartDate(request.getStartDate() != null ? request.getStartDate() : LocalDateTime.now());
                    existing.setEndDate(request.getEndDate());
                    existing.setUsageCount(0); // Reset usage count
                    existing.setUsageLimit(request.getUsageLimit());
                    
                    return existing;
                })
                .orElseGet(() -> {
                    // No existing subscription - create new one
                    log.info("Creating new subscription for user {} to service {}", userId, request.getServiceId());
                    return UserEntitlement.builder()
                            .userId(userId)
                            .serviceId(request.getServiceId())
                            .entitlementStatus(EntitlementStatus.ACTIVE)
                            .startDate(request.getStartDate() != null ? request.getStartDate() : LocalDateTime.now())
                            .endDate(request.getEndDate())
                            .usageCount(0)
                            .usageLimit(request.getUsageLimit())
                            .build();
                });
        
        entitlement = entitlementRepository.save(entitlement);
        log.info("User {} successfully subscribed to service {}", userId, request.getServiceId());
        
        return mapToResponse(entitlement, service);
    }
    
    /**
     * Unsubscribe user from a service
     */
    @Transactional
    public void unsubscribe(String userId, UUID serviceId) {
        log.info("User {} unsubscribing from service {}", userId, serviceId);
        
        UserEntitlement entitlement = entitlementRepository.findByUserIdAndServiceId(userId, serviceId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found"));
        
        if (entitlement.getEntitlementStatus() == EntitlementStatus.CANCELLED) {
            throw new IllegalStateException("Subscription already cancelled");
        }
        
        // Update status to CANCELLED
        entitlement.setEntitlementStatus(EntitlementStatus.CANCELLED);
        entitlementRepository.save(entitlement);
        
        log.info("User {} successfully unsubscribed from service {}", userId, serviceId);
    }
    
    /**
     * Get all subscriptions for a user
     */
    @Transactional(readOnly = true)
    public UserSubscriptionsResponse getUserSubscriptions(String userId, String status) {
        log.info("Fetching subscriptions for user {} with status filter: {}", userId, status);
        
        List<UserEntitlement> entitlements;
        
        if (status != null && !status.isEmpty()) {
            EntitlementStatus entitlementStatus = EntitlementStatus.valueOf(status.toUpperCase());
            entitlements = entitlementRepository.findByUserIdAndEntitlementStatus(userId, entitlementStatus);
        } else {
            entitlements = entitlementRepository.findByUserId(userId);
        }
        
        List<SubscriptionResponse> subscriptions = entitlements.stream()
                .map(entitlement -> {
                    PartnerService service = serviceRepository.findById(entitlement.getServiceId())
                            .orElse(null);
                    return mapToResponse(entitlement, service);
                })
                .collect(Collectors.toList());
        
        long activeCount = entitlements.stream()
                .filter(e -> e.getEntitlementStatus() == EntitlementStatus.ACTIVE)
                .count();
        
        return UserSubscriptionsResponse.builder()
                .userId(userId)
                .totalSubscriptions(subscriptions.size())
                .activeSubscriptions((int) activeCount)
                .subscriptions(subscriptions)
                .build();
    }
    
    /**
     * Map entitlement entity to response DTO
     */
    private SubscriptionResponse mapToResponse(UserEntitlement entitlement, PartnerService service) {
        SubscriptionResponse.SubscriptionResponseBuilder builder = SubscriptionResponse.builder()
                .id(entitlement.getId())
                .serviceId(entitlement.getServiceId())
                .status(entitlement.getEntitlementStatus().name())
                .startDate(entitlement.getStartDate())
                .endDate(entitlement.getEndDate())
                .usageCount(entitlement.getUsageCount())
                .usageLimit(entitlement.getUsageLimit())
                .subscribedAt(entitlement.getCreatedAt());
        
        if (service != null) {
            builder.serviceName(service.getName());
            builder.serviceCategory(service.getCategory());
            builder.serviceType(service.getServiceType());
            
            // Get partner name if available
            if (service.getPartner() != null) {
                builder.partnerName(service.getPartner().getName());
            }
        }
        
        return builder.build();
    }
}

// Made with Bob
