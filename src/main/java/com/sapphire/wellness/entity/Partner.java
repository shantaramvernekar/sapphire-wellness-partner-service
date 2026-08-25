package com.sapphire.wellness.entity;

import com.sapphire.wellness.enums.PartnerStatus;
import com.sapphire.wellness.enums.PartnerType;
import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Type;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Partner entity representing wellness partners (gyms, labs, clinics, etc.)
 * Includes JSONB metadata support for labels, annotations, tags, and links
 */
@Entity
@Table(name = "partner")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Partner {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "partner_code", unique = true, nullable = false, length = 50)
    private String partnerCode;
    
    @Column(nullable = false, length = 255)
    private String name;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "partner_type", nullable = false, length = 50)
    private PartnerType partnerType;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PartnerStatus status = PartnerStatus.DRAFT;
    
    @Column(name = "onboarding_date")
    private LocalDateTime onboardingDate;
    
    @Column(nullable = false, length = 50)
    private String country;
    
    @Column(nullable = false, length = 50)
    private String timezone;
    
    @Column(name = "contact_email", nullable = false, length = 255)
    private String contactEmail;
    
    @Column(name = "contact_phone", length = 50)
    private String contactPhone;
    
    // JSONB metadata fields
    @Type(JsonBinaryType.class)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> labels = new HashMap<>();
    
    @Type(JsonBinaryType.class)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> annotations = new HashMap<>();
    
    @Type(JsonBinaryType.class)
    @Column(columnDefinition = "jsonb")
    private List<String> tags = new ArrayList<>();
    
    @Type(JsonBinaryType.class)
    @Column(columnDefinition = "jsonb")
    private List<Map<String, String>> links = new ArrayList<>();
    
    // Audit fields
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @Column(name = "created_by", length = 100)
    private String createdBy;
    
    @Column(name = "updated_by", length = 100)
    private String updatedBy;
    
    /**
     * JPA lifecycle callback - set timestamps on entity creation
     */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = PartnerStatus.DRAFT;
        }
        if (labels == null) {
            labels = new HashMap<>();
        }
        if (annotations == null) {
            annotations = new HashMap<>();
        }
        if (tags == null) {
            tags = new ArrayList<>();
        }
        if (links == null) {
            links = new ArrayList<>();
        }
    }
    
    /**
     * JPA lifecycle callback - update timestamp on entity modification
     */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

// Made with Bob
