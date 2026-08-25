package com.sapphire.wellness.repository;

import com.sapphire.wellness.entity.Partner;
import com.sapphire.wellness.enums.PartnerStatus;
import com.sapphire.wellness.enums.PartnerType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Partner entity
 * Provides CRUD operations and custom queries
 */
@Repository
public interface PartnerRepository extends JpaRepository<Partner, UUID> {
    
    Optional<Partner> findByPartnerCode(String partnerCode);
    
    Page<Partner> findByStatus(PartnerStatus status, Pageable pageable);
    
    Page<Partner> findByPartnerType(PartnerType partnerType, Pageable pageable);
    
    @Query("SELECT p FROM Partner p WHERE " +
           "(:status IS NULL OR p.status = :status) AND " +
           "(:partnerType IS NULL OR p.partnerType = :partnerType) AND " +
           "(:country IS NULL OR p.country = :country)")
    Page<Partner> findByFilters(
        @Param("status") PartnerStatus status,
        @Param("partnerType") PartnerType partnerType,
        @Param("country") String country,
        Pageable pageable
    );
    
    boolean existsByPartnerCode(String partnerCode);
}

// Made with Bob
