package com.sapphire.wellness.service;

import com.sapphire.wellness.dto.subscription.SubscriptionRequest;
import com.sapphire.wellness.dto.subscription.SubscriptionResponse;
import com.sapphire.wellness.dto.subscription.UserSubscriptionsResponse;
import com.sapphire.wellness.entity.Partner;
import com.sapphire.wellness.entity.PartnerService;
import com.sapphire.wellness.entity.UserEntitlement;
import com.sapphire.wellness.enums.EntitlementStatus;
import com.sapphire.wellness.enums.PartnerStatus;
import com.sapphire.wellness.enums.PartnerType;
import com.sapphire.wellness.enums.ServiceStatus;
import com.sapphire.wellness.exception.DuplicateResourceException;
import com.sapphire.wellness.exception.ResourceNotFoundException;
import com.sapphire.wellness.repository.PartnerServiceRepository;
import com.sapphire.wellness.repository.UserEntitlementRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link SubscriptionService}.
 * Covers subscribing (new + upsert for cancelled/expired entitlements), unsubscribing,
 * and fetching user subscriptions with optional status filters.
 */
@ExtendWith(MockitoExtension.class)
class SubscriptionServiceTest {

    private static final String USER_ID = "user-sub-001";

    @Mock
    private UserEntitlementRepository entitlementRepository;

    @Mock
    private PartnerServiceRepository serviceRepository;

    @InjectMocks
    private SubscriptionService subscriptionService;

    // ---------------------------------------------------------------
    // subscribe
    // ---------------------------------------------------------------

    @Test
    void subscribe_newSubscription_success() {
        // Arrange
        UUID serviceId = UUID.randomUUID();
        PartnerService service = buildActiveService(serviceId);
        SubscriptionRequest request = buildSubscriptionRequest(serviceId);
        UserEntitlement saved = buildEntitlement(UUID.randomUUID(), USER_ID, serviceId, EntitlementStatus.ACTIVE);

        when(serviceRepository.findById(serviceId)).thenReturn(Optional.of(service));
        when(entitlementRepository.findByUserIdAndServiceId(USER_ID, serviceId)).thenReturn(Optional.empty());
        when(entitlementRepository.save(any(UserEntitlement.class))).thenReturn(saved);

        // Act
        SubscriptionResponse response = subscriptionService.subscribe(USER_ID, request);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getStatus()).isEqualTo("ACTIVE");
        verify(entitlementRepository).save(any(UserEntitlement.class));
    }

    @Test
    void subscribe_serviceNotFound_throwsResourceNotFoundException() {
        // Arrange
        UUID serviceId = UUID.randomUUID();
        SubscriptionRequest request = buildSubscriptionRequest(serviceId);

        when(serviceRepository.findById(serviceId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> subscriptionService.subscribe(USER_ID, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(serviceId.toString());
    }

    @Test
    void subscribe_serviceNotActive_throwsIllegalStateException() {
        // Arrange
        UUID serviceId = UUID.randomUUID();
        PartnerService service = buildService(serviceId, ServiceStatus.DRAFT);
        SubscriptionRequest request = buildSubscriptionRequest(serviceId);

        when(serviceRepository.findById(serviceId)).thenReturn(Optional.of(service));

        // Act & Assert
        assertThatThrownBy(() -> subscriptionService.subscribe(USER_ID, request))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("inactive");
    }

    @Test
    void subscribe_alreadyActiveSubscription_throwsDuplicateResourceException() {
        // Arrange
        UUID serviceId = UUID.randomUUID();
        PartnerService service = buildActiveService(serviceId);
        SubscriptionRequest request = buildSubscriptionRequest(serviceId);
        UserEntitlement existing = buildEntitlement(UUID.randomUUID(), USER_ID, serviceId, EntitlementStatus.ACTIVE);

        when(serviceRepository.findById(serviceId)).thenReturn(Optional.of(service));
        when(entitlementRepository.findByUserIdAndServiceId(USER_ID, serviceId)).thenReturn(Optional.of(existing));

        // Act & Assert
        assertThatThrownBy(() -> subscriptionService.subscribe(USER_ID, request))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void subscribe_cancelledSubscription_reactivatesExistingRecord() {
        // Arrange
        UUID serviceId = UUID.randomUUID();
        PartnerService service = buildActiveService(serviceId);
        SubscriptionRequest request = buildSubscriptionRequest(serviceId);
        UserEntitlement existing = buildEntitlement(UUID.randomUUID(), USER_ID, serviceId, EntitlementStatus.CANCELLED);

        when(serviceRepository.findById(serviceId)).thenReturn(Optional.of(service));
        when(entitlementRepository.findByUserIdAndServiceId(USER_ID, serviceId)).thenReturn(Optional.of(existing));
        when(entitlementRepository.save(any(UserEntitlement.class))).thenReturn(existing);

        // Act
        subscriptionService.subscribe(USER_ID, request);

        // Assert
        assertThat(existing.getEntitlementStatus()).isEqualTo(EntitlementStatus.ACTIVE);
        verify(entitlementRepository).save(existing);
    }

    @Test
    void subscribe_expiredSubscription_reactivatesExistingRecord() {
        // Arrange
        UUID serviceId = UUID.randomUUID();
        PartnerService service = buildActiveService(serviceId);
        SubscriptionRequest request = buildSubscriptionRequest(serviceId);
        UserEntitlement existing = buildEntitlement(UUID.randomUUID(), USER_ID, serviceId, EntitlementStatus.EXPIRED);

        when(serviceRepository.findById(serviceId)).thenReturn(Optional.of(service));
        when(entitlementRepository.findByUserIdAndServiceId(USER_ID, serviceId)).thenReturn(Optional.of(existing));
        when(entitlementRepository.save(any(UserEntitlement.class))).thenReturn(existing);

        // Act
        subscriptionService.subscribe(USER_ID, request);

        // Assert
        assertThat(existing.getEntitlementStatus()).isEqualTo(EntitlementStatus.ACTIVE);
    }

    @Test
    void subscribe_suspendedSubscription_reactivatesExistingRecord() {
        // Arrange
        UUID serviceId = UUID.randomUUID();
        PartnerService service = buildActiveService(serviceId);
        SubscriptionRequest request = buildSubscriptionRequest(serviceId);
        UserEntitlement existing = buildEntitlement(UUID.randomUUID(), USER_ID, serviceId, EntitlementStatus.SUSPENDED);

        when(serviceRepository.findById(serviceId)).thenReturn(Optional.of(service));
        when(entitlementRepository.findByUserIdAndServiceId(USER_ID, serviceId)).thenReturn(Optional.of(existing));
        when(entitlementRepository.save(any(UserEntitlement.class))).thenReturn(existing);

        // Act
        subscriptionService.subscribe(USER_ID, request);

        // Assert
        assertThat(existing.getEntitlementStatus()).isEqualTo(EntitlementStatus.ACTIVE);
    }

    // ---------------------------------------------------------------
    // unsubscribe
    // ---------------------------------------------------------------

    @Test
    void unsubscribe_activeSubscription_setsStatusToCancelled() {
        // Arrange
        UUID serviceId = UUID.randomUUID();
        UserEntitlement entitlement = buildEntitlement(UUID.randomUUID(), USER_ID, serviceId, EntitlementStatus.ACTIVE);

        when(entitlementRepository.findByUserIdAndServiceId(USER_ID, serviceId)).thenReturn(Optional.of(entitlement));
        when(entitlementRepository.save(any(UserEntitlement.class))).thenReturn(entitlement);

        // Act
        subscriptionService.unsubscribe(USER_ID, serviceId);

        // Assert
        assertThat(entitlement.getEntitlementStatus()).isEqualTo(EntitlementStatus.CANCELLED);
        verify(entitlementRepository).save(entitlement);
    }

    @Test
    void unsubscribe_subscriptionNotFound_throwsResourceNotFoundException() {
        // Arrange
        UUID serviceId = UUID.randomUUID();

        when(entitlementRepository.findByUserIdAndServiceId(USER_ID, serviceId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> subscriptionService.unsubscribe(USER_ID, serviceId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void unsubscribe_alreadyCancelled_throwsIllegalStateException() {
        // Arrange
        UUID serviceId = UUID.randomUUID();
        UserEntitlement entitlement = buildEntitlement(UUID.randomUUID(), USER_ID, serviceId, EntitlementStatus.CANCELLED);

        when(entitlementRepository.findByUserIdAndServiceId(USER_ID, serviceId)).thenReturn(Optional.of(entitlement));

        // Act & Assert
        assertThatThrownBy(() -> subscriptionService.unsubscribe(USER_ID, serviceId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("already cancelled");
    }

    // ---------------------------------------------------------------
    // getUserSubscriptions
    // ---------------------------------------------------------------

    @Test
    void getUserSubscriptions_noStatusFilter_returnsAllSubscriptions() {
        // Arrange
        UUID serviceId = UUID.randomUUID();
        UserEntitlement entitlement = buildEntitlement(UUID.randomUUID(), USER_ID, serviceId, EntitlementStatus.ACTIVE);
        PartnerService service = buildActiveService(serviceId);

        when(entitlementRepository.findByUserId(USER_ID)).thenReturn(List.of(entitlement));
        when(serviceRepository.findById(serviceId)).thenReturn(Optional.of(service));

        // Act
        UserSubscriptionsResponse response = subscriptionService.getUserSubscriptions(USER_ID, null);

        // Assert
        assertThat(response.getUserId()).isEqualTo(USER_ID);
        assertThat(response.getTotalSubscriptions()).isEqualTo(1);
        assertThat(response.getActiveSubscriptions()).isEqualTo(1);
    }

    @Test
    void getUserSubscriptions_emptyStatusFilter_returnsAllSubscriptions() {
        // Arrange
        UUID serviceId = UUID.randomUUID();
        UserEntitlement entitlement = buildEntitlement(UUID.randomUUID(), USER_ID, serviceId, EntitlementStatus.ACTIVE);
        PartnerService service = buildActiveService(serviceId);

        when(entitlementRepository.findByUserId(USER_ID)).thenReturn(List.of(entitlement));
        when(serviceRepository.findById(serviceId)).thenReturn(Optional.of(service));

        // Act
        UserSubscriptionsResponse response = subscriptionService.getUserSubscriptions(USER_ID, "");

        // Assert
        assertThat(response.getTotalSubscriptions()).isEqualTo(1);
    }

    @Test
    void getUserSubscriptions_withCancelledFilter_returnsFilteredResults() {
        // Arrange
        UUID serviceId = UUID.randomUUID();
        UserEntitlement cancelled = buildEntitlement(UUID.randomUUID(), USER_ID, serviceId, EntitlementStatus.CANCELLED);
        PartnerService service = buildActiveService(serviceId);

        when(entitlementRepository.findByUserIdAndEntitlementStatus(USER_ID, EntitlementStatus.CANCELLED))
                .thenReturn(List.of(cancelled));
        when(serviceRepository.findById(serviceId)).thenReturn(Optional.of(service));

        // Act
        UserSubscriptionsResponse response = subscriptionService.getUserSubscriptions(USER_ID, "CANCELLED");

        // Assert
        assertThat(response.getTotalSubscriptions()).isEqualTo(1);
        assertThat(response.getActiveSubscriptions()).isEqualTo(0);
    }

    @Test
    void getUserSubscriptions_serviceNotFound_returnsResponseWithNullServiceName() {
        // Arrange
        UUID serviceId = UUID.randomUUID();
        UserEntitlement entitlement = buildEntitlement(UUID.randomUUID(), USER_ID, serviceId, EntitlementStatus.ACTIVE);

        when(entitlementRepository.findByUserId(USER_ID)).thenReturn(List.of(entitlement));
        when(serviceRepository.findById(serviceId)).thenReturn(Optional.empty());

        // Act
        UserSubscriptionsResponse response = subscriptionService.getUserSubscriptions(USER_ID, null);

        // Assert
        assertThat(response.getTotalSubscriptions()).isEqualTo(1);
        assertThat(response.getSubscriptions().get(0).getServiceName()).isNull();
    }

    @Test
    void getUserSubscriptions_noSubscriptions_returnsEmptyResponse() {
        // Arrange
        when(entitlementRepository.findByUserId(USER_ID)).thenReturn(List.of());

        // Act
        UserSubscriptionsResponse response = subscriptionService.getUserSubscriptions(USER_ID, null);

        // Assert
        assertThat(response.getTotalSubscriptions()).isEqualTo(0);
        assertThat(response.getActiveSubscriptions()).isEqualTo(0);
        assertThat(response.getSubscriptions()).isEmpty();
    }

    // ---------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------

    private SubscriptionRequest buildSubscriptionRequest(UUID serviceId) {
        return SubscriptionRequest.builder()
                .serviceId(serviceId)
                .build();
    }

    private PartnerService buildActiveService(UUID id) {
        return buildService(id, ServiceStatus.ACTIVE);
    }

    private PartnerService buildService(UUID id, ServiceStatus status) {
        Partner partner = new Partner();
        partner.setId(UUID.randomUUID());
        partner.setName("Test Partner");
        partner.setPartnerType(PartnerType.GYM);
        partner.setStatus(PartnerStatus.ACTIVE);
        partner.setContactEmail("partner@example.com");
        partner.setCountry("IN");
        partner.setTimezone("Asia/Kolkata");
        partner.setPartnerCode("PARTNER-001");

        return PartnerService.builder()
                .id(id)
                .partner(partner)
                .serviceCode("SVC-001")
                .name("Test Service")
                .category("FITNESS")
                .serviceType("ONLINE")
                .status(status)
                .build();
    }

    private UserEntitlement buildEntitlement(UUID id, String userId, UUID serviceId, EntitlementStatus status) {
        return UserEntitlement.builder()
                .id(id)
                .userId(userId)
                .serviceId(serviceId)
                .entitlementStatus(status)
                .startDate(LocalDateTime.now())
                .usageCount(0)
                .build();
    }
}
