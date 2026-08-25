package com.sapphire.wellness.enums;

/**
 * Enum representing the status of a user entitlement
 */
public enum EntitlementStatus {
    /**
     * Entitlement is active and user has access
     */
    ACTIVE,
    
    /**
     * Entitlement has expired (end_date reached)
     */
    EXPIRED,
    
    /**
     * Entitlement is temporarily suspended
     */
    SUSPENDED,
    
    /**
     * Entitlement was cancelled by user or admin
     */
    CANCELLED
}

// Made with Bob
