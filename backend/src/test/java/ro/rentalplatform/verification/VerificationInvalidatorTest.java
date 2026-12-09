package ro.rentalplatform.verification;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import ro.rentalplatform.listing.domain.PropertyType;
import ro.rentalplatform.listing.event.ListingCoordinatesChangedEvent;
import ro.rentalplatform.listing.event.ListingTypeChangedEvent;
import ro.rentalplatform.listing.service.ListingVerificationService;
import ro.rentalplatform.user.event.UserNameChangedEvent;
import ro.rentalplatform.user.service.UserService;
import ro.rentalplatform.verification.config.VerificationProperties;
import ro.rentalplatform.verification.domain.AuditAction;
import ro.rentalplatform.verification.domain.VerificationRequest;
import ro.rentalplatform.verification.domain.VerificationStatus;
import ro.rentalplatform.verification.domain.VerificationType;
import ro.rentalplatform.verification.repository.VerificationRequestRepository;
import ro.rentalplatform.verification.service.VerificationAuditLogger;
import ro.rentalplatform.verification.service.VerificationInvalidator;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VerificationInvalidatorTest {

    private static final Instant NOW = Instant.parse("2026-12-09T18:00:00Z");
    private static final Long USER_ID = 10L;
    private static final Long LISTING_ID = 20L;

    @Mock
    private VerificationRequestRepository requestRepository;
    @Mock
    private VerificationAuditLogger auditLogger;
    @Mock
    private UserService userService;
    @Mock
    private ListingVerificationService listingVerificationService;
    @Mock
    private ApplicationEventPublisher eventPublisher;

    private VerificationInvalidator invalidator;

    @BeforeEach
    void setUp() {
        invalidator = new VerificationInvalidator(
                requestRepository,
                auditLogger,
                userService,
                listingVerificationService,
                new VerificationProperties(),
                eventPublisher,
                Clock.fixed(NOW, ZoneOffset.UTC)
        );
    }

    @Test
    void moving50MetersKeepsListingVerified() {
        // ~50m spre nord (0.00045 grade latitudine ≈ 50m)
        invalidator.onListingCoordinatesChanged(
                new ListingCoordinatesChangedEvent(LISTING_ID, 44.43000, 26.10000, 44.43045, 26.10000)
        );

        verify(listingVerificationService, never()).clearPropertyVerification(any());
        verify(requestRepository, never()).saveAll(any());
    }

    @Test
    void moving150MetersRevokesApprovedPropertyVerification() {
        VerificationRequest approved = VerificationRequest.builder()
                .id(5L)
                .userId(USER_ID)
                .listingId(LISTING_ID)
                .type(VerificationType.PROPERTY)
                .status(VerificationStatus.APPROVED)
                .createdAt(NOW)
                .build();
        when(requestRepository.findByListingIdAndTypeAndStatus(
                LISTING_ID, VerificationType.PROPERTY, VerificationStatus.APPROVED
        )).thenReturn(List.of(approved));

        // ~150m spre nord (0.00135 grade latitudine ≈ 150m)
        invalidator.onListingCoordinatesChanged(
                new ListingCoordinatesChangedEvent(LISTING_ID, 44.43000, 26.10000, 44.43135, 26.10000)
        );

        assertEquals(VerificationStatus.REVOKED, approved.getStatus());
        verify(listingVerificationService).clearPropertyVerification(LISTING_ID);
        verify(auditLogger).log(5L, null, AuditAction.AUTO_REVOKED);
        verify(eventPublisher).publishEvent(any(Object.class));
    }

    @Test
    void changingListingTypeRevokesApprovedPropertyVerification() {
        VerificationRequest approved = VerificationRequest.builder()
                .id(6L)
                .userId(USER_ID)
                .listingId(LISTING_ID)
                .type(VerificationType.PROPERTY)
                .status(VerificationStatus.APPROVED)
                .createdAt(NOW)
                .build();
        when(requestRepository.findByListingIdAndTypeAndStatus(
                LISTING_ID, VerificationType.PROPERTY, VerificationStatus.APPROVED
        )).thenReturn(List.of(approved));

        invalidator.onListingTypeChanged(
                new ListingTypeChangedEvent(LISTING_ID, PropertyType.APARTMENT, PropertyType.HOUSE)
        );

        assertEquals(VerificationStatus.REVOKED, approved.getStatus());
        verify(listingVerificationService).clearPropertyVerification(LISTING_ID);
    }

    @Test
    void changingUserNameRevokesApprovedIdentityVerification() {
        VerificationRequest approved = VerificationRequest.builder()
                .id(7L)
                .userId(USER_ID)
                .type(VerificationType.IDENTITY)
                .status(VerificationStatus.APPROVED)
                .createdAt(NOW)
                .build();
        when(requestRepository.findByUserIdAndTypeAndStatus(
                USER_ID, VerificationType.IDENTITY, VerificationStatus.APPROVED
        )).thenReturn(List.of(approved));

        invalidator.onUserNameChanged(new UserNameChangedEvent(USER_ID, "Ion Pop", "Ion Ionescu"));

        assertEquals(VerificationStatus.REVOKED, approved.getStatus());
        verify(userService).clearIdentityVerification(USER_ID);
        verify(auditLogger).log(7L, null, AuditAction.AUTO_REVOKED);
    }
}
