package com.sapphire.wellness.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * PartnerAddress entity representing partner addresses
 */
@Entity
@Table(name = "partner_address")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PartnerAddress {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "partner_id", nullable = false)
    private UUID partnerId;
    
    @Column(name = "address_type", nullable = false, length = 30)
    private String addressType; // REGISTERED, OPERATIONAL, BILLING, SHIPPING
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String line1;
    
    @Column(columnDefinition = "TEXT")
    private String line2;
    
    @Column(nullable = false, length = 100)
    private String city;
    
    @Column(nullable = false, length = 100)
    private String state;
    
    @Column(nullable = false, length = 100)
    private String country;
    
    @Column(name = "postal_code", nullable = false, length = 20)
    private String postalCode;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

// Made with Bob
