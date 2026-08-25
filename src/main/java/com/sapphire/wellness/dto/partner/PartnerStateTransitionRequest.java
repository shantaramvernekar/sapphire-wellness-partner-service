package com.sapphire.wellness.dto.partner;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for partner state transitions (verify, activate, suspend, terminate)
 * Used for endpoints that change partner status
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PartnerStateTransitionRequest {
    
    /**
     * User ID of the person performing the state transition
     * Required for audit trail
     */
    @NotBlank(message = "User ID is required")
    private String userId;
    
    /**
     * Optional reason for the state transition
     * Useful for suspend/terminate operations
     */
    private String reason;
    
    /**
     * Optional notes or comments about the transition
     * Can include additional context or instructions
     */
    private String notes;
}

// Made with Bob
