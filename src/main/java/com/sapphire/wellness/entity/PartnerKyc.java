package com.sapphire.wellness.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * PartnerKyc entity representing partner KYC documents
 */
@Entity
@Table(name = "partner_kyc", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"partner_id", "document_type"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PartnerKyc {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "partner_id", nullable = false)
    private UUID partnerId;
    
    @Column(name = "document_type", nullable = false, length = 50)
    private String documentType; // GST, PAN, LICENSE, INCORPORATION_CERT, TAX_ID, BUSINESS_LICENSE
    
    @Column(name = "document_number", nullable = false, length = 100)
    private String documentNumber;
    
    @Column(name = "document_url", columnDefinition = "TEXT")
    private String documentUrl;
    
    @Column(name = "verification_status", nullable = false, length = 30)
    private String verificationStatus = "PENDING"; // PENDING, VERIFIED, REJECTED, EXPIRED
    
    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;
    
    @Column(name = "verified_by", length = 100)
    private String verifiedBy;
    
    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (verificationStatus == null) {
            verificationStatus = "PENDING";
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

// Made with Bob
