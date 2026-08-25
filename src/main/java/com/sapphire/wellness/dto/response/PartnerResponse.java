package com.sapphire.wellness.dto.response;

import com.sapphire.wellness.dto.common.MetadataDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for Partner
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PartnerResponse {
    private UUID id;
    private String status;
    private PartnerSpecDto spec;
    private MetadataDto metadata;
    private List<AddressDto> addresses = new ArrayList<>();
    private List<KycDto> kycDocuments = new ArrayList<>();
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PartnerSpecDto {
        private String partnerCode;
        private String name;
        private String partnerType;
        private String contactEmail;
        private String contactPhone;
        private String country;
        private String timezone;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AddressDto {
        private UUID id;
        private String addressType;
        private String line1;
        private String line2;
        private String city;
        private String state;
        private String country;
        private String postalCode;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KycDto {
        private UUID id;
        private String documentType;
        private String documentNumber;
        private String documentUrl;
        private String verificationStatus;
        private LocalDateTime verifiedAt;
        private String verifiedBy;
    }
}

// Made with Bob
