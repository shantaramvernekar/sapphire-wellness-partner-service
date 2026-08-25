package com.sapphire.wellness.dto.request;

import com.sapphire.wellness.dto.common.MetadataDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Request DTO for creating a partner
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PartnerCreateRequest {
    
    @Valid
    @NotNull(message = "Spec is required")
    private PartnerSpecDto spec;
    
    @Valid
    private MetadataDto metadata = new MetadataDto();
    
    @Valid
    private List<AddressDto> addresses = new ArrayList<>();
    
    @Valid
    private List<KycDto> kycDocuments = new ArrayList<>();
    
    @NotBlank(message = "User ID is required")
    private String userId;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PartnerSpecDto {
        @NotBlank(message = "Partner code is required")
        @Size(min = 3, max = 50, message = "Partner code must be between 3 and 50 characters")
        @Pattern(regexp = "^[A-Z0-9-]+$", message = "Partner code must contain only uppercase letters, numbers, and hyphens")
        private String partnerCode;
        
        @NotBlank(message = "Name is required")
        @Size(min = 3, max = 255, message = "Name must be between 3 and 255 characters")
        private String name;
        
        @NotBlank(message = "Partner type is required")
        private String partnerType;
        
        @NotBlank(message = "Contact email is required")
        @Email(message = "Invalid email format")
        private String contactEmail;
        
        @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Invalid phone number format")
        private String contactPhone;
        
        @NotBlank(message = "Country is required")
        @Size(min = 2, max = 2, message = "Country must be ISO 3166-1 alpha-2 code")
        private String country;
        
        @NotBlank(message = "Timezone is required")
        private String timezone;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AddressDto {
        @NotBlank(message = "Address type is required")
        private String addressType; // REGISTERED, OPERATIONAL, BILLING, SHIPPING
        
        @NotBlank(message = "Address line1 is required")
        private String line1;
        
        private String line2;
        
        @NotBlank(message = "City is required")
        private String city;
        
        @NotBlank(message = "State is required")
        private String state;
        
        @NotBlank(message = "Country is required")
        private String country;
        
        @NotBlank(message = "Postal code is required")
        private String postalCode;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KycDto {
        @NotBlank(message = "Document type is required")
        private String documentType; // GST, PAN, LICENSE, INCORPORATION_CERT, TAX_ID, BUSINESS_LICENSE
        
        @NotBlank(message = "Document number is required")
        private String documentNumber;
        
        private String documentUrl;
    }
}

// Made with Bob
