package com.sapphire.wellness.service;

import com.sapphire.wellness.dto.partner.PartnerStateTransitionRequest;
import com.sapphire.wellness.dto.request.PartnerCreateRequest;
import com.sapphire.wellness.dto.response.PartnerResponse;
import com.sapphire.wellness.entity.Partner;
import com.sapphire.wellness.enums.PartnerStatus;
import com.sapphire.wellness.enums.PartnerType;
import com.sapphire.wellness.exception.DuplicateResourceException;
import com.sapphire.wellness.exception.ResourceNotFoundException;
import com.sapphire.wellness.repository.PartnerAddressRepository;
import com.sapphire.wellness.repository.PartnerKycRepository;
import com.sapphire.wellness.repository.PartnerRepository;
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
 * Unit tests for {@link PartnerManagementService}.
 * Covers partner creation, full lifecycle state transitions
 * (DRAFT→SUBMITTED→VERIFIED→ACTIVE→SUSPENDED/TERMINATED, DRAFT/SUBMITTED→REJECTED),
 * update, paginated list, and not-found scenarios.
 */
@ExtendWith(MockitoExtension.class)
class PartnerManagementServiceTest {

    private static final String PARTNER_CODE = "PARTNER-001";
    private static final String PARTNER_NAME = "Test Partner";
    private static final String USER_ID = "user-123";
    private static final String CONTACT_EMAIL = "partner@example.com";
    private static final String COUNTRY = "IN";
    private static final String TIMEZONE = "Asia/Kolkata";
    private static final String PARTNER_TYPE = "GYM";

    @Mock
    private PartnerRepository partnerRepository;

    @Mock
    private PartnerAddressRepository partnerAddressRepository;

    @Mock
    private PartnerKycRepository partnerKycRepository;

    @InjectMocks
    private PartnerManagementService partnerManagementService;

    // ---------------------------------------------------------------
    // createPartner
    // ---------------------------------------------------------------

    @Test
    void createPartner_success_returnsDraftResponse() {
        // Arrange
        PartnerCreateRequest request = buildCreateRequest();
        Partner savedPartner = buildPartner(UUID.randomUUID(), PartnerStatus.DRAFT);

        when(partnerRepository.existsByPartnerCode(PARTNER_CODE)).thenReturn(false);
        when(partnerRepository.save(any(Partner.class))).thenReturn(savedPartner);
        when(partnerAddressRepository.findByPartnerId(savedPartner.getId())).thenReturn(List.of());
        when(partnerKycRepository.findByPartnerId(savedPartner.getId())).thenReturn(List.of());

        // Act
        PartnerResponse response = partnerManagementService.createPartner(request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getStatus()).isEqualTo("DRAFT");
        verify(partnerRepository).save(any(Partner.class));
    }

    @Test
    void createPartner_duplicateCode_throwsDuplicateResourceException() {
        // Arrange
        PartnerCreateRequest request = buildCreateRequest();

        when(partnerRepository.existsByPartnerCode(PARTNER_CODE)).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> partnerManagementService.createPartner(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining(PARTNER_CODE);
    }

    @Test
    void createPartner_withNullMetadata_success() {
        // Arrange
        PartnerCreateRequest request = buildCreateRequest();
        request.setMetadata(null);
        Partner savedPartner = buildPartner(UUID.randomUUID(), PartnerStatus.DRAFT);

        when(partnerRepository.existsByPartnerCode(PARTNER_CODE)).thenReturn(false);
        when(partnerRepository.save(any(Partner.class))).thenReturn(savedPartner);
        when(partnerAddressRepository.findByPartnerId(savedPartner.getId())).thenReturn(List.of());
        when(partnerKycRepository.findByPartnerId(savedPartner.getId())).thenReturn(List.of());

        // Act
        PartnerResponse response = partnerManagementService.createPartner(request);

        // Assert
        assertThat(response).isNotNull();
    }

    // ---------------------------------------------------------------
    // getPartner
    // ---------------------------------------------------------------

    @Test
    void getPartner_found_returnsResponse() {
        // Arrange
        UUID id = UUID.randomUUID();
        Partner partner = buildPartner(id, PartnerStatus.ACTIVE);

        when(partnerRepository.findById(id)).thenReturn(Optional.of(partner));
        when(partnerAddressRepository.findByPartnerId(id)).thenReturn(List.of());
        when(partnerKycRepository.findByPartnerId(id)).thenReturn(List.of());

        // Act
        PartnerResponse response = partnerManagementService.getPartner(id);

        // Assert
        assertThat(response.getId()).isEqualTo(id);
        assertThat(response.getStatus()).isEqualTo("ACTIVE");
    }

    @Test
    void getPartner_notFound_throwsResourceNotFoundException() {
        // Arrange
        UUID id = UUID.randomUUID();

        when(partnerRepository.findById(id)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> partnerManagementService.getPartner(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(id.toString());
    }

    // ---------------------------------------------------------------
    // listPartners
    // ---------------------------------------------------------------

    @Test
    void listPartners_returnsPagedResults() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        UUID id = UUID.randomUUID();
        Partner partner = buildPartner(id, PartnerStatus.ACTIVE);
        Page<Partner> page = new PageImpl<>(List.of(partner));

        when(partnerRepository.findAll(pageable)).thenReturn(page);
        when(partnerAddressRepository.findByPartnerId(id)).thenReturn(List.of());
        when(partnerKycRepository.findByPartnerId(id)).thenReturn(List.of());

        // Act
        Page<PartnerResponse> result = partnerManagementService.listPartners(pageable);

        // Assert
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    // ---------------------------------------------------------------
    // updatePartner
    // ---------------------------------------------------------------

    @Test
    void updatePartner_found_savesAndReturnsResponse() {
        // Arrange
        UUID id = UUID.randomUUID();
        Partner existing = buildPartner(id, PartnerStatus.ACTIVE);
        PartnerCreateRequest request = buildCreateRequest();

        when(partnerRepository.findById(id)).thenReturn(Optional.of(existing));
        when(partnerRepository.save(any(Partner.class))).thenReturn(existing);
        when(partnerAddressRepository.findByPartnerId(id)).thenReturn(List.of());
        when(partnerKycRepository.findByPartnerId(id)).thenReturn(List.of());

        // Act
        PartnerResponse response = partnerManagementService.updatePartner(id, request);

        // Assert
        assertThat(response).isNotNull();
        verify(partnerRepository).save(any(Partner.class));
    }

    @Test
    void updatePartner_notFound_throwsResourceNotFoundException() {
        // Arrange
        UUID id = UUID.randomUUID();

        when(partnerRepository.findById(id)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> partnerManagementService.updatePartner(id, buildCreateRequest()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ---------------------------------------------------------------
    // submitPartner  (DRAFT → SUBMITTED)
    // ---------------------------------------------------------------

    @Test
    void submitPartner_fromDraft_transitionsToSubmitted() {
        // Arrange
        UUID id = UUID.randomUUID();
        Partner partner = buildPartner(id, PartnerStatus.DRAFT);
        PartnerStateTransitionRequest req = buildTransitionRequest();

        when(partnerRepository.findById(id)).thenReturn(Optional.of(partner));
        when(partnerRepository.save(any(Partner.class))).thenReturn(partner);
        when(partnerAddressRepository.findByPartnerId(id)).thenReturn(List.of());
        when(partnerKycRepository.findByPartnerId(id)).thenReturn(List.of());

        // Act
        partnerManagementService.submitPartner(id, req);

        // Assert
        assertThat(partner.getStatus()).isEqualTo(PartnerStatus.SUBMITTED);
    }

    @Test
    void submitPartner_notDraft_throwsIllegalStateException() {
        // Arrange
        UUID id = UUID.randomUUID();
        Partner partner = buildPartner(id, PartnerStatus.ACTIVE);

        when(partnerRepository.findById(id)).thenReturn(Optional.of(partner));

        // Act & Assert
        assertThatThrownBy(() -> partnerManagementService.submitPartner(id, buildTransitionRequest()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("DRAFT");
    }

    @Test
    void submitPartner_notFound_throwsResourceNotFoundException() {
        // Arrange
        UUID id = UUID.randomUUID();

        when(partnerRepository.findById(id)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> partnerManagementService.submitPartner(id, buildTransitionRequest()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ---------------------------------------------------------------
    // verifyPartner  (SUBMITTED → VERIFIED)
    // ---------------------------------------------------------------

    @Test
    void verifyPartner_fromSubmitted_transitionsToVerified() {
        // Arrange
        UUID id = UUID.randomUUID();
        Partner partner = buildPartner(id, PartnerStatus.SUBMITTED);
        PartnerStateTransitionRequest req = buildTransitionRequest();

        when(partnerRepository.findById(id)).thenReturn(Optional.of(partner));
        when(partnerRepository.save(any(Partner.class))).thenReturn(partner);
        when(partnerAddressRepository.findByPartnerId(id)).thenReturn(List.of());
        when(partnerKycRepository.findByPartnerId(id)).thenReturn(List.of());

        // Act
        partnerManagementService.verifyPartner(id, req);

        // Assert
        assertThat(partner.getStatus()).isEqualTo(PartnerStatus.VERIFIED);
    }

    @Test
    void verifyPartner_notSubmitted_throwsIllegalStateException() {
        // Arrange
        UUID id = UUID.randomUUID();
        Partner partner = buildPartner(id, PartnerStatus.DRAFT);

        when(partnerRepository.findById(id)).thenReturn(Optional.of(partner));

        // Act & Assert
        assertThatThrownBy(() -> partnerManagementService.verifyPartner(id, buildTransitionRequest()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("SUBMITTED");
    }

    @Test
    void verifyPartner_notFound_throwsResourceNotFoundException() {
        // Arrange
        UUID id = UUID.randomUUID();

        when(partnerRepository.findById(id)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> partnerManagementService.verifyPartner(id, buildTransitionRequest()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ---------------------------------------------------------------
    // activatePartner  (DRAFT or VERIFIED → ACTIVE)
    // ---------------------------------------------------------------

    @Test
    void activatePartner_fromDraft_transitionsToActive() {
        // Arrange
        UUID id = UUID.randomUUID();
        Partner partner = buildPartner(id, PartnerStatus.DRAFT);
        PartnerStateTransitionRequest req = buildTransitionRequest();

        when(partnerRepository.findById(id)).thenReturn(Optional.of(partner));
        when(partnerRepository.save(any(Partner.class))).thenReturn(partner);
        when(partnerAddressRepository.findByPartnerId(id)).thenReturn(List.of());
        when(partnerKycRepository.findByPartnerId(id)).thenReturn(List.of());

        // Act
        partnerManagementService.activatePartner(id, req);

        // Assert
        assertThat(partner.getStatus()).isEqualTo(PartnerStatus.ACTIVE);
    }

    @Test
    void activatePartner_fromVerified_transitionsToActive() {
        // Arrange
        UUID id = UUID.randomUUID();
        Partner partner = buildPartner(id, PartnerStatus.VERIFIED);
        PartnerStateTransitionRequest req = buildTransitionRequest();

        when(partnerRepository.findById(id)).thenReturn(Optional.of(partner));
        when(partnerRepository.save(any(Partner.class))).thenReturn(partner);
        when(partnerAddressRepository.findByPartnerId(id)).thenReturn(List.of());
        when(partnerKycRepository.findByPartnerId(id)).thenReturn(List.of());

        // Act
        partnerManagementService.activatePartner(id, req);

        // Assert
        assertThat(partner.getStatus()).isEqualTo(PartnerStatus.ACTIVE);
    }

    @Test
    void activatePartner_notDraftOrVerified_throwsIllegalStateException() {
        // Arrange
        UUID id = UUID.randomUUID();
        Partner partner = buildPartner(id, PartnerStatus.SUSPENDED);

        when(partnerRepository.findById(id)).thenReturn(Optional.of(partner));

        // Act & Assert
        assertThatThrownBy(() -> partnerManagementService.activatePartner(id, buildTransitionRequest()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("DRAFT or VERIFIED");
    }

    @Test
    void activatePartner_notFound_throwsResourceNotFoundException() {
        // Arrange
        UUID id = UUID.randomUUID();

        when(partnerRepository.findById(id)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> partnerManagementService.activatePartner(id, buildTransitionRequest()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ---------------------------------------------------------------
    // suspendPartner  (ACTIVE → SUSPENDED)
    // ---------------------------------------------------------------

    @Test
    void suspendPartner_fromActive_transitionsToSuspended() {
        // Arrange
        UUID id = UUID.randomUUID();
        Partner partner = buildPartner(id, PartnerStatus.ACTIVE);
        PartnerStateTransitionRequest req = buildTransitionRequest();

        when(partnerRepository.findById(id)).thenReturn(Optional.of(partner));
        when(partnerRepository.save(any(Partner.class))).thenReturn(partner);
        when(partnerAddressRepository.findByPartnerId(id)).thenReturn(List.of());
        when(partnerKycRepository.findByPartnerId(id)).thenReturn(List.of());

        // Act
        partnerManagementService.suspendPartner(id, req);

        // Assert
        assertThat(partner.getStatus()).isEqualTo(PartnerStatus.SUSPENDED);
    }

    @Test
    void suspendPartner_notActive_throwsIllegalStateException() {
        // Arrange
        UUID id = UUID.randomUUID();
        Partner partner = buildPartner(id, PartnerStatus.DRAFT);

        when(partnerRepository.findById(id)).thenReturn(Optional.of(partner));

        // Act & Assert
        assertThatThrownBy(() -> partnerManagementService.suspendPartner(id, buildTransitionRequest()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("ACTIVE");
    }

    @Test
    void suspendPartner_notFound_throwsResourceNotFoundException() {
        // Arrange
        UUID id = UUID.randomUUID();

        when(partnerRepository.findById(id)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> partnerManagementService.suspendPartner(id, buildTransitionRequest()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ---------------------------------------------------------------
    // terminatePartner  (ACTIVE or SUSPENDED → TERMINATED)
    // ---------------------------------------------------------------

    @Test
    void terminatePartner_fromActive_transitionsToTerminated() {
        // Arrange
        UUID id = UUID.randomUUID();
        Partner partner = buildPartner(id, PartnerStatus.ACTIVE);
        PartnerStateTransitionRequest req = buildTransitionRequest();

        when(partnerRepository.findById(id)).thenReturn(Optional.of(partner));
        when(partnerRepository.save(any(Partner.class))).thenReturn(partner);
        when(partnerAddressRepository.findByPartnerId(id)).thenReturn(List.of());
        when(partnerKycRepository.findByPartnerId(id)).thenReturn(List.of());

        // Act
        partnerManagementService.terminatePartner(id, req);

        // Assert
        assertThat(partner.getStatus()).isEqualTo(PartnerStatus.TERMINATED);
    }

    @Test
    void terminatePartner_fromSuspended_transitionsToTerminated() {
        // Arrange
        UUID id = UUID.randomUUID();
        Partner partner = buildPartner(id, PartnerStatus.SUSPENDED);
        PartnerStateTransitionRequest req = buildTransitionRequest();

        when(partnerRepository.findById(id)).thenReturn(Optional.of(partner));
        when(partnerRepository.save(any(Partner.class))).thenReturn(partner);
        when(partnerAddressRepository.findByPartnerId(id)).thenReturn(List.of());
        when(partnerKycRepository.findByPartnerId(id)).thenReturn(List.of());

        // Act
        partnerManagementService.terminatePartner(id, req);

        // Assert
        assertThat(partner.getStatus()).isEqualTo(PartnerStatus.TERMINATED);
    }

    @Test
    void terminatePartner_notActiveOrSuspended_throwsIllegalStateException() {
        // Arrange
        UUID id = UUID.randomUUID();
        Partner partner = buildPartner(id, PartnerStatus.DRAFT);

        when(partnerRepository.findById(id)).thenReturn(Optional.of(partner));

        // Act & Assert
        assertThatThrownBy(() -> partnerManagementService.terminatePartner(id, buildTransitionRequest()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("ACTIVE or SUSPENDED");
    }

    @Test
    void terminatePartner_notFound_throwsResourceNotFoundException() {
        // Arrange
        UUID id = UUID.randomUUID();

        when(partnerRepository.findById(id)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> partnerManagementService.terminatePartner(id, buildTransitionRequest()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ---------------------------------------------------------------
    // rejectPartner  (DRAFT or SUBMITTED → REJECTED)
    // ---------------------------------------------------------------

    @Test
    void rejectPartner_fromDraft_transitionsToRejected() {
        // Arrange
        UUID id = UUID.randomUUID();
        Partner partner = buildPartner(id, PartnerStatus.DRAFT);
        PartnerStateTransitionRequest req = buildTransitionRequest();

        when(partnerRepository.findById(id)).thenReturn(Optional.of(partner));
        when(partnerRepository.save(any(Partner.class))).thenReturn(partner);
        when(partnerAddressRepository.findByPartnerId(id)).thenReturn(List.of());
        when(partnerKycRepository.findByPartnerId(id)).thenReturn(List.of());

        // Act
        partnerManagementService.rejectPartner(id, req);

        // Assert
        assertThat(partner.getStatus()).isEqualTo(PartnerStatus.REJECTED);
    }

    @Test
    void rejectPartner_fromSubmitted_transitionsToRejected() {
        // Arrange
        UUID id = UUID.randomUUID();
        Partner partner = buildPartner(id, PartnerStatus.SUBMITTED);
        PartnerStateTransitionRequest req = buildTransitionRequest();

        when(partnerRepository.findById(id)).thenReturn(Optional.of(partner));
        when(partnerRepository.save(any(Partner.class))).thenReturn(partner);
        when(partnerAddressRepository.findByPartnerId(id)).thenReturn(List.of());
        when(partnerKycRepository.findByPartnerId(id)).thenReturn(List.of());

        // Act
        partnerManagementService.rejectPartner(id, req);

        // Assert
        assertThat(partner.getStatus()).isEqualTo(PartnerStatus.REJECTED);
    }

    @Test
    void rejectPartner_notDraftOrSubmitted_throwsIllegalStateException() {
        // Arrange
        UUID id = UUID.randomUUID();
        Partner partner = buildPartner(id, PartnerStatus.ACTIVE);

        when(partnerRepository.findById(id)).thenReturn(Optional.of(partner));

        // Act & Assert
        assertThatThrownBy(() -> partnerManagementService.rejectPartner(id, buildTransitionRequest()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("DRAFT or SUBMITTED");
    }

    @Test
    void rejectPartner_notFound_throwsResourceNotFoundException() {
        // Arrange
        UUID id = UUID.randomUUID();

        when(partnerRepository.findById(id)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> partnerManagementService.rejectPartner(id, buildTransitionRequest()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ---------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------

    private PartnerCreateRequest buildCreateRequest() {
        PartnerCreateRequest.PartnerSpecDto spec = new PartnerCreateRequest.PartnerSpecDto();
        spec.setPartnerCode(PARTNER_CODE);
        spec.setName(PARTNER_NAME);
        spec.setPartnerType(PARTNER_TYPE);
        spec.setContactEmail(CONTACT_EMAIL);
        spec.setCountry(COUNTRY);
        spec.setTimezone(TIMEZONE);

        PartnerCreateRequest request = new PartnerCreateRequest();
        request.setSpec(spec);
        request.setUserId(USER_ID);
        return request;
    }

    private Partner buildPartner(UUID id, PartnerStatus status) {
        Partner partner = new Partner();
        partner.setId(id);
        partner.setPartnerCode(PARTNER_CODE);
        partner.setName(PARTNER_NAME);
        partner.setPartnerType(PartnerType.GYM);
        partner.setStatus(status);
        partner.setContactEmail(CONTACT_EMAIL);
        partner.setCountry(COUNTRY);
        partner.setTimezone(TIMEZONE);
        return partner;
    }

    private PartnerStateTransitionRequest buildTransitionRequest() {
        return PartnerStateTransitionRequest.builder()
                .userId(USER_ID)
                .reason("test reason")
                .build();
    }
}
