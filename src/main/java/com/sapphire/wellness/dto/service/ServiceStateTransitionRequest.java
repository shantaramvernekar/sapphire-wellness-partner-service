package com.sapphire.wellness.dto.service;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for service state transitions (activate, pause, retire)
 * Used for endpoints that change service status
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceStateTransitionRequest {
    
    /**
     * User ID of the person performing the state transition
     * Required for audit trail
     */
    @NotBlank(message = "User ID is required")
    private String userId;
    
    /**
     * Optional reason for the state transition
     * Useful for pause/retire operations
     */
    private String reason;
    
    /**
     * Optional notes or comments about the transition
     * Can include additional context or instructions
     */
    private String notes;
}

// Made with Bob
