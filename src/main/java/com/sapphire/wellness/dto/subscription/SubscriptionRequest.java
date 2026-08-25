package com.sapphire.wellness.dto.subscription;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Request DTO for subscribing to a service
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionRequest {
    
    /**
     * Service ID to subscribe to
     */
    @NotNull(message = "Service ID is required")
    private UUID serviceId;
    
    /**
     * Subscription start date (optional, defaults to now)
     */
    private LocalDateTime startDate;
    
    /**
     * Subscription end date (optional, null = unlimited)
     */
    private LocalDateTime endDate;
    
    /**
     * Maximum usage count (optional, null = unlimited)
     */
    private Integer usageLimit;
}

// Made with Bob
