package com.sapphire.wellness.enums;

/**
 * Service lifecycle status
 * DRAFT → REVIEW → ACTIVE → PAUSED → RETIRED
 * REVIEW can also transition to REJECTED
 */
public enum ServiceStatus {
    DRAFT,
    REVIEW,
    REJECTED,
    ACTIVE,
    PAUSED,
    RETIRED
}

// Made with Bob
