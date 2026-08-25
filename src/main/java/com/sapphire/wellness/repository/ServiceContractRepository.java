package com.sapphire.wellness.repository;

import com.sapphire.wellness.entity.ServiceContract;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for ServiceContract entity
 */
@Repository
public interface ServiceContractRepository extends JpaRepository<ServiceContract, UUID> {
    
    /**
     * Find all contract records for a service
     */
    List<ServiceContract> findByServiceId(UUID serviceId);
    
    /**
     * Find active contract for a service
     */
    Optional<ServiceContract> findByServiceIdAndStatus(UUID serviceId, com.sapphire.wellness.enums.ContractStatus status);
    
    /**
     * Delete all contract records for a service
     */
    void deleteByServiceId(UUID serviceId);
}

// Made with Bob
