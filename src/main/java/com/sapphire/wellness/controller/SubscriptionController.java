package com.sapphire.wellness.controller;

import com.sapphire.wellness.dto.subscription.SubscriptionRequest;
import com.sapphire.wellness.dto.subscription.SubscriptionResponse;
import com.sapphire.wellness.dto.subscription.UserSubscriptionsResponse;
import com.sapphire.wellness.service.SubscriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * REST controller for user subscription management
 */
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Slf4j
public class SubscriptionController {
    
    private final SubscriptionService subscriptionService;
    
    /**
     * Subscribe user to a service
     * POST /users/{userId}/subscriptions
     */
    @PostMapping("/{userId:.+}/subscriptions")
    public ResponseEntity<SubscriptionResponse> subscribe(
            @PathVariable String userId,
            @Valid @RequestBody SubscriptionRequest request) {
        log.info("Received subscription request for user {} to service {}", userId, request.getServiceId());
        SubscriptionResponse response = subscriptionService.subscribe(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    /**
     * Unsubscribe user from a service
     * DELETE /users/{userId}/subscriptions/{serviceId}
     */
    @DeleteMapping("/{userId:.+}/subscriptions/{serviceId}")
    public ResponseEntity<Map<String, Object>> unsubscribe(
            @PathVariable String userId,
            @PathVariable UUID serviceId) {
        log.info("Received unsubscribe request for user {} from service {}", userId, serviceId);
        subscriptionService.unsubscribe(userId, serviceId);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Successfully unsubscribed from service");
        response.put("userId", userId);
        response.put("serviceId", serviceId);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get all subscriptions for a user
     * GET /users/{userId}/subscriptions?status=ACTIVE
     */
    @GetMapping("/{userId:.+}/subscriptions")
    public ResponseEntity<UserSubscriptionsResponse> getUserSubscriptions(
            @PathVariable String userId,
            @RequestParam(required = false) String status) {
        log.info("Received request to fetch subscriptions for user {} with status filter: {}", userId, status);
        UserSubscriptionsResponse response = subscriptionService.getUserSubscriptions(userId, status);
        return ResponseEntity.ok(response);
    }
}

// Made with Bob
