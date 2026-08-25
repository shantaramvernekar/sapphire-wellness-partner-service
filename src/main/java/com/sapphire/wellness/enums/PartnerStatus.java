package com.sapphire.wellness.enums;

/**
 * Partner lifecycle status
 * DRAFT → SUBMITTED → VERIFIED → ACTIVE → SUSPENDED → TERMINATED
 * SUBMITTED can also transition to REJECTED
 */
public enum PartnerStatus {
    DRAFT,
    SUBMITTED,
    VERIFIED,
    REJECTED,
    ACTIVE,
    SUSPENDED,
    TERMINATED
}

// Made with Bob
