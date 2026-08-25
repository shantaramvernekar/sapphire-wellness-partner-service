package com.sapphire.wellness.service;

import com.sapphire.wellness.dto.service.ServiceCreateRequest;
import com.sapphire.wellness.dto.service.ServiceResponse;
import com.sapphire.wellness.dto.service.ServiceStateTransitionRequest;
import com.sapphire.wellness.entity.Partner;
import com.sapphire.wellness.entity.PartnerService;
import com.sapphire.wellness.enums.PartnerStatus;
import com.sapphire.wellness.enums.PartnerType;
import com.sapphire.wellness.enums.ServiceStatus;
import com.sapphire.wellness.exception.DuplicateResourceException;
import com.sapphire.wellness.exception.ResourceNotFoundException;
import com.sapphire.wellness.repository.PartnerRepository;
import com.sapphire.wellness.repository.PartnerServiceRepository;
import com.sapphire.wellness.repository.ServiceAvailabilityRepository;
import com.sapphire.wellness.repository.ServiceContractRepository;
import com.sapphire.wellness.repository.ServicePricingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link ServiceManagementService}.
 * Covers service creation (including null metadata/JSONB fields and pgvector embedding validation),
 * full lifecycle transitions (DRAFT→ACTIVE, ACTIVE→PAUSED/RETIRED, DRAFT/REVIEW→REJECTED),
 * partial updates, and not-found scenarios.
 */
@ExtendWith(MockitoExtension.class)
class ServiceManagementServiceTest {

    private static final String SERVICE_CODE = "SVC-001";
    private static final String SERVICE_NAME = "Test Service";
    private static final String USER_ID = "user-456";
    private static final String CATEGORY = "FITNESS";
    private static final String SERVICE_TYPE = "ONLINE";

    @Mock
    private PartnerServiceRepository partnerServiceRepository;

    @Mock
    private PartnerRepository partnerRepository;

    @Mock
    private ServicePricingRepository servicePricingRepository;

    @Mock
    private ServiceAvailabilityRepository serviceAvailabilityRepository;

    @Mock
    private ServiceContractRepository serviceContractRepository;

    @InjectMocks
    private ServiceManagementService serviceManagementService;

    // ---------------------------------------------------------------
    // createService
    // ---------------------------------------------------------------

    @Test
    void createService_success_returnsDraftResponse() {
        // Arrange
        UUID partnerId = UUID.randomUUID();
        Partner partner = buildPartner(partnerId);
        ServiceCreateRequest request = buildCreateRequest();
        PartnerService saved = buildService(UUID.randomUUID(), partner, ServiceStatus.DRAFT);

        when(partnerRepository.findById(partnerId)).thenReturn(Optional.of(partner));
        when(partnerServiceRepository.existsByPartnerIdAndServiceCode(partnerId, SERVICE_CODE)).thenReturn(false);
        when(partnerServiceRepository.save(any(PartnerService.class))).thenReturn(saved);
        when(servicePricingRepository.findByServiceId(any())).thenReturn(List.of());
        when(serviceAvailabilityRepository.findByServiceId(any())).thenReturn(List.of());
        when(serviceContractRepository.findByServiceId(any())).thenReturn(List.of());

        // Act
        ServiceResponse response = serviceManagementService.createService(partnerId, request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getStatus()).isEqualTo(ServiceStatus.DRAFT);
    }

    @Test
    void createService_nullSpec_throwsIllegalArgumentException() {
        // Arrange
        UUID partnerId = UUID.randomUUID();
        ServiceCreateRequest request = new ServiceCreateRequest();
        request.setSpec(null);
        request.setUserId(USER_ID);

        // Act & Assert
        assertThatThrownBy(() -> serviceManagementService.createService(partnerId, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Spec is required");
    }

    @Test
    void createService_partnerNotFound_throwsResourceNotFoundException() {
        // Arrange
        UUID partnerId = UUID.randomUUID();
        ServiceCreateRequest request = buildCreateRequest();

        when(partnerRepository.findById(partnerId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> serviceManagementService.createService(partnerId, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(partnerId.toString());
    }

    @Test
    void createService_duplicateServiceCode_throwsDuplicateResourceException() {
        // Arrange
        UUID partnerId = UUID.randomUUID();
        Partner partner = buildPartner(partnerId);
        ServiceCreateRequest request = buildCreateRequest();

        when(partnerRepository.findById(partnerId)).thenReturn(Optional.of(partner));
        when(partnerServiceRepository.existsByPartnerIdAndServiceCode(partnerId, SERVICE_CODE)).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> serviceManagementService.createService(partnerId, request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining(SERVICE_CODE);
    }

    @Test
    void createService_withNullMetadataAndNullEmbedding_success() {
        // Arrange
        UUID partnerId = UUID.randomUUID();
        Partner partner = buildPartner(partnerId);
        ServiceCreateRequest request = buildCreateRequest();
        request.setMetadata(null);
        request.setEmbedding(null);
        PartnerService saved = buildService(UUID.randomUUID(), partner, ServiceStatus.DRAFT);

        when(partnerRepository.findById(partnerId)).thenReturn(Optional.of(partner));
        when(partnerServiceRepository.existsByPartnerIdAndServiceCode(partnerId, SERVICE_CODE)).thenReturn(false);
        when(partnerServiceRepository.save(any(PartnerService.class))).thenReturn(saved);
        when(servicePricingRepository.findByServiceId(any())).thenReturn(List.of());
        when(serviceAvailabilityRepository.findByServiceId(any())).thenReturn(List.of());
        when(serviceContractRepository.findByServiceId(any())).thenReturn(List.of());

        // Act
        ServiceResponse response = serviceManagementService.createService(partnerId, request);

        // Assert
        assertThat(response).isNotNull();
    }

    @Test
    void createService_emptyEmbeddingVector_throwsIllegalArgumentException() {
        // Arrange
        UUID partnerId = UUID.randomUUID();
        Partner partner = buildPartner(partnerId);
        ServiceCreateRequest request = buildCreateRequest();
        request.setEmbedding(List.of());

        when(partnerRepository.findById(partnerId)).thenReturn(Optional.of(partner));
        when(partnerServiceRepository.existsByPartnerIdAndServiceCode(partnerId, SERVICE_CODE)).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> serviceManagementService.createService(partnerId, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("empty");
    }

    @Test
    void createService_wrongEmbeddingDimensions_throwsIllegalArgumentException() {
        // Arrange
        UUID partnerId = UUID.randomUUID();
        Partner partner = buildPartner(partnerId);
        ServiceCreateRequest request = buildCreateRequest();
        request.setEmbedding(List.of(1.0, 2.0, 3.0)); // only 3 dimensions, not 1024

        when(partnerRepository.findById(partnerId)).thenReturn(Optional.of(partner));
        when(partnerServiceRepository.existsByPartnerIdAndServiceCode(partnerId, SERVICE_CODE)).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> serviceManagementService.createService(partnerId, request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("1024");
    }

    // ---------------------------------------------------------------
    // getServiceById
    // ---------------------------------------------------------------

    @Test
    void getServiceById_found_returnsResponse() {
        // Arrange
        UUID serviceId = UUID.randomUUID();
        Partner partner = buildPartner(UUID.randomUUID());
        PartnerService service = buildService(serviceId, partner, ServiceStatus.ACTIVE);

        when(partnerServiceRepository.findById(serviceId)).thenReturn(Optional.of(service));
        when(servicePricingRepository.findByServiceId(serviceId)).thenReturn(List.of());
        when(serviceAvailabilityRepository.findByServiceId(serviceId)).thenReturn(List.of());
        when(serviceContractRepository.findByServiceId(serviceId)).thenReturn(List.of());

        // Act
        ServiceResponse response = serviceManagementService.getServiceById(serviceId);

        // Assert
        assertThat(response.getId()).isEqualTo(serviceId);
        assertThat(response.getStatus()).isEqualTo(ServiceStatus.ACTIVE);
    }

    @Test
    void getServiceById_notFound_throwsResourceNotFoundException() {
        // Arrange
        UUID serviceId = UUID.randomUUID();

        when(partnerServiceRepository.findById(serviceId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> serviceManagementService.getServiceById(serviceId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(serviceId.toString());
    }

    // ---------------------------------------------------------------
    // listAllServices
    // ---------------------------------------------------------------

    @Test
    void listAllServices_returnsPagedResults() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        UUID serviceId = UUID.randomUUID();
        Partner partner = buildPartner(UUID.randomUUID());
        PartnerService service = buildService(serviceId, partner, ServiceStatus.ACTIVE);
        Page<PartnerService> page = new PageImpl<>(List.of(service));

        when(partnerServiceRepository.findAll(pageable)).thenReturn(page);
        when(servicePricingRepository.findByServiceId(serviceId)).thenReturn(List.of());
        when(serviceAvailabilityRepository.findByServiceId(serviceId)).thenReturn(List.of());
        when(serviceContractRepository.findByServiceId(serviceId)).thenReturn(List.of());

        // Act
        Page<ServiceResponse> result = serviceManagementService.listAllServices(pageable);

        // Assert
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    // ---------------------------------------------------------------
    // getServicesByPartnerId
    // ---------------------------------------------------------------

    @Test
    void getServicesByPartnerId_success_returnsList() {
        // Arrange
        UUID partnerId = UUID.randomUUID();
        UUID serviceId = UUID.randomUUID();
        Partner partner = buildPartner(partnerId);
        PartnerService service = buildService(serviceId, partner, ServiceStatus.ACTIVE);

        when(partnerRepository.existsById(partnerId)).thenReturn(true);
        when(partnerServiceRepository.findByPartnerId(partnerId)).thenReturn(List.of(service));
        when(servicePricingRepository.findByServiceId(serviceId)).thenReturn(List.of());
        when(serviceAvailabilityRepository.findByServiceId(serviceId)).thenReturn(List.of());
        when(serviceContractRepository.findByServiceId(serviceId)).thenReturn(List.of());

        // Act
        List<ServiceResponse> result = serviceManagementService.getServicesByPartnerId(partnerId);

        // Assert
        assertThat(result).hasSize(1);
    }

    @Test
    void getServicesByPartnerId_partnerNotFound_throwsResourceNotFoundException() {
        // Arrange
        UUID partnerId = UUID.randomUUID();

        when(partnerRepository.existsById(partnerId)).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> serviceManagementService.getServicesByPartnerId(partnerId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ---------------------------------------------------------------
    // updateService
    // ---------------------------------------------------------------

    @Test
    void updateService_found_savesAndReturnsResponse() {
        // Arrange
        UUID serviceId = UUID.randomUUID();
        Partner partner = buildPartner(UUID.randomUUID());
        PartnerService service = buildService(serviceId, partner, ServiceStatus.DRAFT);
        ServiceCreateRequest request = buildCreateRequest();

        when(partnerServiceRepository.findById(serviceId)).thenReturn(Optional.of(service));
        when(partnerServiceRepository.save(any(PartnerService.class))).thenReturn(service);
        when(servicePricingRepository.findByServiceId(serviceId)).thenReturn(List.of());
        when(serviceAvailabilityRepository.findByServiceId(serviceId)).thenReturn(List.of());
        when(serviceContractRepository.findByServiceId(serviceId)).thenReturn(List.of());

        // Act
        ServiceResponse response = serviceManagementService.updateService(serviceId, request);

        // Assert
        assertThat(response).isNotNull();
        verify(partnerServiceRepository).save(any(PartnerService.class));
    }

    @Test
    void updateService_notFound_throwsResourceNotFoundException() {
        // Arrange
        UUID serviceId = UUID.randomUUID();

        when(partnerServiceRepository.findById(serviceId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> serviceManagementService.updateService(serviceId, buildCreateRequest()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ---------------------------------------------------------------
    // patchService
    // ---------------------------------------------------------------

    @Test
    void patchService_partialSpecUpdate_success() {
        // Arrange
        UUID serviceId = UUID.randomUUID();
        Partner partner = buildPartner(UUID.randomUUID());
        PartnerService service = buildService(serviceId, partner, ServiceStatus.DRAFT);

        ServiceCreateRequest.ServiceSpecDto spec = new ServiceCreateRequest.ServiceSpecDto();
        spec.setName("Updated Name");
        ServiceCreateRequest request = new ServiceCreateRequest();
        request.setSpec(spec);
        request.setUserId(USER_ID);

        when(partnerServiceRepository.findById(serviceId)).thenReturn(Optional.of(service));
        when(partnerServiceRepository.save(any(PartnerService.class))).thenReturn(service);
        when(servicePricingRepository.findByServiceId(serviceId)).thenReturn(List.of());
        when(serviceAvailabilityRepository.findByServiceId(serviceId)).thenReturn(List.of());
        when(serviceContractRepository.findByServiceId(serviceId)).thenReturn(List.of());

        // Act
        ServiceResponse response = serviceManagementService.patchService(serviceId, request);

        // Assert
        assertThat(response).isNotNull();
        verify(partnerServiceRepository).save(any(PartnerService.class));
    }

    @Test
    void patchService_notFound_throwsResourceNotFoundException() {
        // Arrange
        UUID serviceId = UUID.randomUUID();
        ServiceCreateRequest request = new ServiceCreateRequest();
        request.setUserId(USER_ID);

        when(partnerServiceRepository.findById(serviceId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> serviceManagementService.patchService(serviceId, request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ---------------------------------------------------------------
    // activateService  (DRAFT or REVIEW → ACTIVE)
    // ---------------------------------------------------------------

    @Test
    void activateService_fromDraft_transitionsToActive() {
        // Arrange
        UUID serviceId = UUID.randomUUID();
        Partner partner = buildPartner(UUID.randomUUID());
        PartnerService service = buildService(serviceId, partner, ServiceStatus.DRAFT);
        ServiceStateTransitionRequest req = buildTransitionRequest();

        when(partnerServiceRepository.findById(serviceId)).thenReturn(Optional.of(service));
        when(partnerServiceRepository.save(any(PartnerService.class))).thenReturn(service);
        when(servicePricingRepository.findByServiceId(serviceId)).thenReturn(List.of());
        when(serviceAvailabilityRepository.findByServiceId(serviceId)).thenReturn(List.of());
        when(serviceContractRepository.findByServiceId(serviceId)).thenReturn(List.of());

        // Act
        serviceManagementService.activateService(serviceId, req);

        // Assert
        assertThat(service.getStatus()).isEqualTo(ServiceStatus.ACTIVE);
    }

    @Test
    void activateService_fromReview_transitionsToActive() {
        // Arrange
        UUID serviceId = UUID.randomUUID();
        Partner partner = buildPartner(UUID.randomUUID());
        PartnerService service = buildService(serviceId, partner, ServiceStatus.REVIEW);
        ServiceStateTransitionRequest req = buildTransitionRequest();

        when(partnerServiceRepository.findById(serviceId)).thenReturn(Optional.of(service));
        when(partnerServiceRepository.save(any(PartnerService.class))).thenReturn(service);
        when(servicePricingRepository.findByServiceId(serviceId)).thenReturn(List.of());
        when(serviceAvailabilityRepository.findByServiceId(serviceId)).thenReturn(List.of());
        when(serviceContractRepository.findByServiceId(serviceId)).thenReturn(List.of());

        // Act
        serviceManagementService.activateService(serviceId, req);

        // Assert
        assertThat(service.getStatus()).isEqualTo(ServiceStatus.ACTIVE);
    }

    @Test
    void activateService_notDraftOrReview_throwsIllegalStateException() {
        // Arrange
        UUID serviceId = UUID.randomUUID();
        Partner partner = buildPartner(UUID.randomUUID());
        PartnerService service = buildService(serviceId, partner, ServiceStatus.PAUSED);

        when(partnerServiceRepository.findById(serviceId)).thenReturn(Optional.of(service));

        // Act & Assert
        assertThatThrownBy(() -> serviceManagementService.activateService(serviceId, buildTransitionRequest()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("DRAFT or REVIEW");
    }

    @Test
    void activateService_notFound_throwsResourceNotFoundException() {
        // Arrange
        UUID serviceId = UUID.randomUUID();

        when(partnerServiceRepository.findById(serviceId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> serviceManagementService.activateService(serviceId, buildTransitionRequest()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ---------------------------------------------------------------
    // pauseService  (ACTIVE → PAUSED)
    // ---------------------------------------------------------------

    @Test
    void pauseService_fromActive_transitionsToPaused() {
        // Arrange
        UUID serviceId = UUID.randomUUID();
        Partner partner = buildPartner(UUID.randomUUID());
        PartnerService service = buildService(serviceId, partner, ServiceStatus.ACTIVE);
        ServiceStateTransitionRequest req = buildTransitionRequest();

        when(partnerServiceRepository.findById(serviceId)).thenReturn(Optional.of(service));
        when(partnerServiceRepository.save(any(PartnerService.class))).thenReturn(service);
        when(servicePricingRepository.findByServiceId(serviceId)).thenReturn(List.of());
        when(serviceAvailabilityRepository.findByServiceId(serviceId)).thenReturn(List.of());
        when(serviceContractRepository.findByServiceId(serviceId)).thenReturn(List.of());

        // Act
        serviceManagementService.pauseService(serviceId, req);

        // Assert
        assertThat(service.getStatus()).isEqualTo(ServiceStatus.PAUSED);
    }

    @Test
    void pauseService_notActive_throwsIllegalStateException() {
        // Arrange
        UUID serviceId = UUID.randomUUID();
        Partner partner = buildPartner(UUID.randomUUID());
        PartnerService service = buildService(serviceId, partner, ServiceStatus.DRAFT);

        when(partnerServiceRepository.findById(serviceId)).thenReturn(Optional.of(service));

        // Act & Assert
        assertThatThrownBy(() -> serviceManagementService.pauseService(serviceId, buildTransitionRequest()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("ACTIVE");
    }

    @Test
    void pauseService_notFound_throwsResourceNotFoundException() {
        // Arrange
        UUID serviceId = UUID.randomUUID();

        when(partnerServiceRepository.findById(serviceId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> serviceManagementService.pauseService(serviceId, buildTransitionRequest()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ---------------------------------------------------------------
    // retireService  (ACTIVE or PAUSED → RETIRED)
    // ---------------------------------------------------------------

    @Test
    void retireService_fromActive_transitionsToRetired() {
        // Arrange
        UUID serviceId = UUID.randomUUID();
        Partner partner = buildPartner(UUID.randomUUID());
        PartnerService service = buildService(serviceId, partner, ServiceStatus.ACTIVE);
        ServiceStateTransitionRequest req = buildTransitionRequest();

        when(partnerServiceRepository.findById(serviceId)).thenReturn(Optional.of(service));
        when(partnerServiceRepository.save(any(PartnerService.class))).thenReturn(service);
        when(servicePricingRepository.findByServiceId(serviceId)).thenReturn(List.of());
        when(serviceAvailabilityRepository.findByServiceId(serviceId)).thenReturn(List.of());
        when(serviceContractRepository.findByServiceId(serviceId)).thenReturn(List.of());

        // Act
        serviceManagementService.retireService(serviceId, req);

        // Assert
        assertThat(service.getStatus()).isEqualTo(ServiceStatus.RETIRED);
    }

    @Test
    void retireService_fromPaused_transitionsToRetired() {
        // Arrange
        UUID serviceId = UUID.randomUUID();
        Partner partner = buildPartner(UUID.randomUUID());
        PartnerService service = buildService(serviceId, partner, ServiceStatus.PAUSED);
        ServiceStateTransitionRequest req = buildTransitionRequest();

        when(partnerServiceRepository.findById(serviceId)).thenReturn(Optional.of(service));
        when(partnerServiceRepository.save(any(PartnerService.class))).thenReturn(service);
        when(servicePricingRepository.findByServiceId(serviceId)).thenReturn(List.of());
        when(serviceAvailabilityRepository.findByServiceId(serviceId)).thenReturn(List.of());
        when(serviceContractRepository.findByServiceId(serviceId)).thenReturn(List.of());

        // Act
        serviceManagementService.retireService(serviceId, req);

        // Assert
        assertThat(service.getStatus()).isEqualTo(ServiceStatus.RETIRED);
    }

    @Test
    void retireService_notActiveOrPaused_throwsIllegalStateException() {
        // Arrange
        UUID serviceId = UUID.randomUUID();
        Partner partner = buildPartner(UUID.randomUUID());
        PartnerService service = buildService(serviceId, partner, ServiceStatus.DRAFT);

        when(partnerServiceRepository.findById(serviceId)).thenReturn(Optional.of(service));

        // Act & Assert
        assertThatThrownBy(() -> serviceManagementService.retireService(serviceId, buildTransitionRequest()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("ACTIVE or PAUSED");
    }

    @Test
    void retireService_notFound_throwsResourceNotFoundException() {
        // Arrange
        UUID serviceId = UUID.randomUUID();

        when(partnerServiceRepository.findById(serviceId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> serviceManagementService.retireService(serviceId, buildTransitionRequest()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ---------------------------------------------------------------
    // rejectService  (DRAFT or REVIEW → REJECTED)
    // ---------------------------------------------------------------

    @Test
    void rejectService_fromDraft_transitionsToRejected() {
        // Arrange
        UUID serviceId = UUID.randomUUID();
        Partner partner = buildPartner(UUID.randomUUID());
        PartnerService service = buildService(serviceId, partner, ServiceStatus.DRAFT);
        ServiceStateTransitionRequest req = buildTransitionRequest();

        when(partnerServiceRepository.findById(serviceId)).thenReturn(Optional.of(service));
        when(partnerServiceRepository.save(any(PartnerService.class))).thenReturn(service);
        when(servicePricingRepository.findByServiceId(serviceId)).thenReturn(List.of());
        when(serviceAvailabilityRepository.findByServiceId(serviceId)).thenReturn(List.of());
        when(serviceContractRepository.findByServiceId(serviceId)).thenReturn(List.of());

        // Act
        serviceManagementService.rejectService(serviceId, req);

        // Assert
        assertThat(service.getStatus()).isEqualTo(ServiceStatus.REJECTED);
    }

    @Test
    void rejectService_fromReview_transitionsToRejected() {
        // Arrange
        UUID serviceId = UUID.randomUUID();
        Partner partner = buildPartner(UUID.randomUUID());
        PartnerService service = buildService(serviceId, partner, ServiceStatus.REVIEW);
        ServiceStateTransitionRequest req = buildTransitionRequest();

        when(partnerServiceRepository.findById(serviceId)).thenReturn(Optional.of(service));
        when(partnerServiceRepository.save(any(PartnerService.class))).thenReturn(service);
        when(servicePricingRepository.findByServiceId(serviceId)).thenReturn(List.of());
        when(serviceAvailabilityRepository.findByServiceId(serviceId)).thenReturn(List.of());
        when(serviceContractRepository.findByServiceId(serviceId)).thenReturn(List.of());

        // Act
        serviceManagementService.rejectService(serviceId, req);

        // Assert
        assertThat(service.getStatus()).isEqualTo(ServiceStatus.REJECTED);
    }

    @Test
    void rejectService_notDraftOrReview_throwsIllegalStateException() {
        // Arrange
        UUID serviceId = UUID.randomUUID();
        Partner partner = buildPartner(UUID.randomUUID());
        PartnerService service = buildService(serviceId, partner, ServiceStatus.ACTIVE);

        when(partnerServiceRepository.findById(serviceId)).thenReturn(Optional.of(service));

        // Act & Assert
        assertThatThrownBy(() -> serviceManagementService.rejectService(serviceId, buildTransitionRequest()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("DRAFT or REVIEW");
    }

    @Test
    void rejectService_notFound_throwsResourceNotFoundException() {
        // Arrange
        UUID serviceId = UUID.randomUUID();

        when(partnerServiceRepository.findById(serviceId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> serviceManagementService.rejectService(serviceId, buildTransitionRequest()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ---------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------

    private ServiceCreateRequest buildCreateRequest() {
        ServiceCreateRequest.ServiceSpecDto spec = ServiceCreateRequest.ServiceSpecDto.builder()
                .serviceCode(SERVICE_CODE)
                .name(SERVICE_NAME)
                .category(CATEGORY)
                .serviceType(SERVICE_TYPE)
                .build();

        return ServiceCreateRequest.builder()
                .spec(spec)
                .userId(USER_ID)
                .build();
    }

    private Partner buildPartner(UUID id) {
        Partner partner = new Partner();
        partner.setId(id);
        partner.setPartnerCode("PARTNER-001");
        partner.setName("Test Partner");
        partner.setPartnerType(PartnerType.GYM);
        partner.setStatus(PartnerStatus.ACTIVE);
        partner.setContactEmail("partner@example.com");
        partner.setCountry("IN");
        partner.setTimezone("Asia/Kolkata");
        return partner;
    }

    private PartnerService buildService(UUID id, Partner partner, ServiceStatus status) {
        return PartnerService.builder()
                .id(id)
                .partner(partner)
                .serviceCode(SERVICE_CODE)
                .name(SERVICE_NAME)
                .category(CATEGORY)
                .serviceType(SERVICE_TYPE)
                .status(status)
                .build();
    }

    private ServiceStateTransitionRequest buildTransitionRequest() {
        return ServiceStateTransitionRequest.builder()
                .userId(USER_ID)
                .reason("test reason")
                .build();
    }
}
