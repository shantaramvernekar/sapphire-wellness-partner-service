package com.sapphire.wellness.entity;

import com.sapphire.wellness.enums.ServiceStatus;
import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Type;

import java.time.LocalDateTime;
import java.util.*;

/**
 * PartnerService entity representing services offered by partners
 * Includes JSONB metadata support for labels, annotations, tags, and links
 */
@Entity
@Table(name = "partner_service", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"partner_id", "service_code"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PartnerService {
    
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "partner_id", nullable = false)
    private Partner partner;
    
    @Column(name = "service_code", nullable = false, length = 100)
    private String serviceCode;
    
    @Column(name = "name", nullable = false, length = 255)
    private String name;
    
    @Column(name = "category", length = 50)
    private String category;
    
    @Column(name = "service_type", length = 50)
    private String serviceType;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 30)
    private ServiceStatus status;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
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
    
    // Vector embedding for semantic search (1024 dimensions)
    @Type(JsonBinaryType.class)
    @Column(columnDefinition = "vector(1536)")
    private List<Double> embedding;
    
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
            status = ServiceStatus.DRAFT;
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
