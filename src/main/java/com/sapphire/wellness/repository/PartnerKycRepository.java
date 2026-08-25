package com.sapphire.wellness.repository;

import com.sapphire.wellness.entity.PartnerKyc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository interface for PartnerKyc entity
 */
@Repository
public interface PartnerKycRepository extends JpaRepository<PartnerKyc, UUID> {
    
    List<PartnerKyc> findByPartnerId(UUID partnerId);
    
    void deleteByPartnerId(UUID partnerId);
}

// Made with Bob
