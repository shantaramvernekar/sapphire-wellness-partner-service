package com.sapphire.wellness.dto.service;

import com.sapphire.wellness.dto.common.MetadataDto;
import com.sapphire.wellness.enums.BillingCycle;
import com.sapphire.wellness.enums.Platform;
import com.sapphire.wellness.enums.PricingModel;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * DTO for creating a new service
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceCreateRequest {

    @Valid
    private ServiceSpecDto spec;

    @Valid
    private MetadataDto metadata;

    @Valid
    private List<PricingDto> pricing;

    @Valid
    private List<AvailabilityDto> availability;

    @Valid
    private ContractDto contract;

    // Optional vector embedding for semantic search (1024 dimensions)
    private List<Double> embedding;

    @NotBlank(message = "User ID is required")
    private String userId;

    /**
     * Service specification DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ServiceSpecDto {
        @NotBlank(message = "Service code is required")
        private String serviceCode;

        @NotBlank(message = "Service name is required")
        private String name;

        @NotBlank(message = "Category is required")
        private String category;

        @NotBlank(message = "Service type is required")
        private String serviceType;

        private String description;
    }

    /**
     * Pricing DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PricingDto {
        @NotNull(message = "Pricing model is required")
        private PricingModel pricingModel;

        private String currency;
        private BigDecimal amount;
        private BillingCycle billingCycle;
    }

    /**
     * Availability DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AvailabilityDto {
        private String country;
        private String city;
        
        @NotNull(message = "Platform is required")
        private Platform platform;
    }

    /**
     * Contract DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ContractDto {
        @NotNull(message = "Contract start date is required")
        private LocalDate contractStart;

        @NotNull(message = "Contract end date is required")
        private LocalDate contractEnd;

        private BigDecimal revenueShare;
        private Map<String, Object> sla;
    }
}

// Made with Bob
