package com.sapphire.wellness.dto.subscription;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/**
 * Response DTO for subscription information
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionResponse {
    
    private UUID id;
    private UUID serviceId;
    private String serviceName;
    private String serviceCategory;
    private String serviceType;
    private String partnerName;
    private String status;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Integer usageCount;
    private Integer usageLimit;
    private Integer remainingUsage;
    private Long daysRemaining;
    private LocalDateTime subscribedAt;
    
    /**
     * Calculate remaining usage
     */
    public Integer getRemainingUsage() {
        if (usageLimit == null) {
            return null; // Unlimited
        }
        return Math.max(0, usageLimit - (usageCount != null ? usageCount : 0));
    }
    
    /**
     * Calculate days remaining until expiration
     */
    public Long getDaysRemaining() {
        if (endDate == null) {
            return null; // No expiration
        }
        LocalDateTime now = LocalDateTime.now();
        if (endDate.isBefore(now)) {
            return 0L; // Already expired
        }
        return ChronoUnit.DAYS.between(now, endDate);
    }
}

// Made with Bob
