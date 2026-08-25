package com.sapphire.wellness.dto.common;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Link DTO for related resources
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LinkDto {
    @NotBlank(message = "Link rel is required")
    private String rel;
    
    @NotBlank(message = "Link href is required")
    private String href;
}

// Made with Bob
