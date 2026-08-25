package com.sapphire.wellness.dto.service;

import com.sapphire.wellness.dto.common.MetadataDto;
import com.sapphire.wellness.enums.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * DTO for service response
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceResponse {

    private UUID id;
    private UUID partnerId;
    private ServiceStatus status;
    private ServiceSpecDto spec;
    private MetadataDto metadata;
    private List<PricingDto> pricing;
    private List<AvailabilityDto> availability;
    private ContractDto contract;
    private List<Double> embedding;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Service specification DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ServiceSpecDto {
        private String serviceCode;
        private String name;
        private String category;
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
        private UUID id;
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
        private UUID id;
        private String country;
        private String city;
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
        private UUID id;
        private LocalDate contractStart;
        private LocalDate contractEnd;
        private BigDecimal revenueShare;
        private Map<String, Object> sla;
        private ContractStatus status;
    }
}

// Made with Bob
