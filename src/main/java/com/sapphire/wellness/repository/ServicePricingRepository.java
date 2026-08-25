package com.sapphire.wellness.repository;

import com.sapphire.wellness.entity.ServicePricing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository interface for ServicePricing entity
 */
@Repository
public interface ServicePricingRepository extends JpaRepository<ServicePricing, UUID> {
    
    /**
     * Find all pricing records for a service
     */
    List<ServicePricing> findByServiceId(UUID serviceId);
    
    /**
     * Delete all pricing records for a service
     */
    void deleteByServiceId(UUID serviceId);
}

// Made with Bob
