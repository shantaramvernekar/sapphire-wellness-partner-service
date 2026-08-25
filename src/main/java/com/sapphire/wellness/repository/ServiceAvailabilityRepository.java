package com.sapphire.wellness.repository;

import com.sapphire.wellness.entity.ServiceAvailability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository interface for ServiceAvailability entity
 */
@Repository
public interface ServiceAvailabilityRepository extends JpaRepository<ServiceAvailability, UUID> {
    
    /**
     * Find all availability records for a service
     */
    List<ServiceAvailability> findByServiceId(UUID serviceId);
    
    /**
     * Delete all availability records for a service
     */
    void deleteByServiceId(UUID serviceId);
}

// Made with Bob
