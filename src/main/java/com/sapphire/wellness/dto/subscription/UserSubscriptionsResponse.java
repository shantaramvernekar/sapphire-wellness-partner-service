package com.sapphire.wellness.dto.subscription;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

/**
 * Response DTO for listing user subscriptions with summary
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSubscriptionsResponse {
    
    private String userId;
    private Integer totalSubscriptions;
    private Integer activeSubscriptions;
    private List<SubscriptionResponse> subscriptions;
}

// Made with Bob
