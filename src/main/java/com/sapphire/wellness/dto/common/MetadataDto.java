package com.sapphire.wellness.dto.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.*;

/**
 * Metadata DTO for labels, annotations, tags, and links
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MetadataDto {
    private Map<String, Object> labels = new HashMap<>();
    private Map<String, Object> annotations = new HashMap<>();
    private List<String> tags = new ArrayList<>();
    private List<LinkDto> links = new ArrayList<>();
}

// Made with Bob
