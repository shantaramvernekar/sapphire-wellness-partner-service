package com.sapphire.wellness.entity;

import com.sapphire.wellness.enums.EntitlementStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entity representing user entitlement to a service
 * Maps users to services they can access
 */
@Entity
@Table(name = "user_entitlement",
       uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "service_id"}))
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserEntitlement {
    
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;
    
    @Column(name = "user_id", nullable = false, columnDefinition = "TEXT")
    private String userId;
    
    @Column(name = "service_id", nullable = false)
    private UUID serviceId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id", insertable = false, updatable = false)
    private PartnerService service;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "entitlement_status", nullable = false, length = 30)
    private EntitlementStatus entitlementStatus;
    
    @Column(name = "start_date", nullable = false)
    private LocalDateTime startDate;
    
    @Column(name = "end_date")
    private LocalDateTime endDate;
    
    @Column(name = "usage_count")
    private Integer usageCount = 0;
    
    @Column(name = "usage_limit")
    private Integer usageLimit;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (startDate == null) {
            startDate = LocalDateTime.now();
        }
        if (entitlementStatus == null) {
            entitlementStatus = EntitlementStatus.ACTIVE;
        }
        if (usageCount == null) {
            usageCount = 0;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

// Made with Bob
