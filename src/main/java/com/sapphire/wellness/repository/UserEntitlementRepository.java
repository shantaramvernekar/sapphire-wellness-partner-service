package com.sapphire.wellness.repository;

import com.sapphire.wellness.entity.UserEntitlement;
import com.sapphire.wellness.enums.EntitlementStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for UserEntitlement entity
 */
@Repository
public interface UserEntitlementRepository extends JpaRepository<UserEntitlement, UUID> {
    
    /**
     * Find all entitlements for a specific user
     */
    List<UserEntitlement> findByUserId(String userId);
    
    /**
     * Find all entitlements for a specific user with a specific status
     */
    List<UserEntitlement> findByUserIdAndEntitlementStatus(String userId, EntitlementStatus status);
    
    /**
     * Find entitlement by user ID and service ID
     */
    Optional<UserEntitlement> findByUserIdAndServiceId(String userId, UUID serviceId);
    
    /**
     * Check if user has entitlement to a service
     */
    boolean existsByUserIdAndServiceId(String userId, UUID serviceId);
    
    /**
     * Find all entitlements for a specific service
     */
    List<UserEntitlement> findByServiceId(UUID serviceId);
    
    /**
     * Find all entitlements for a service with specific status
     */
    List<UserEntitlement> findByServiceIdAndEntitlementStatus(UUID serviceId, EntitlementStatus status);
}

// Made with Bob
