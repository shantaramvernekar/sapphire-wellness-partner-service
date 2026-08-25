package com.sapphire.wellness.repository;

import com.sapphire.wellness.entity.PartnerAddress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository interface for PartnerAddress entity
 */
@Repository
public interface PartnerAddressRepository extends JpaRepository<PartnerAddress, UUID> {
    
    List<PartnerAddress> findByPartnerId(UUID partnerId);
    
    void deleteByPartnerId(UUID partnerId);
}

// Made with Bob
