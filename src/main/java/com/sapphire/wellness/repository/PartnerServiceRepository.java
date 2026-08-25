package com.sapphire.wellness.repository;

import com.sapphire.wellness.entity.PartnerService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for PartnerService entity
 */
@Repository
public interface PartnerServiceRepository extends JpaRepository<PartnerService, UUID> {
    
    /**
     * Find all services for a partner
     */
    List<PartnerService> findByPartnerId(UUID partnerId);
    
    /**
     * Find service by partner ID and service code
     */
    Optional<PartnerService> findByPartnerIdAndServiceCode(UUID partnerId, String serviceCode);
    
    /**
     * Check if service exists by partner ID and service code
     */
    boolean existsByPartnerIdAndServiceCode(UUID partnerId, String serviceCode);
    
    /**
     * Find service by service code
     */
    Optional<PartnerService> findByServiceCode(String serviceCode);
}

// Made with Bob
