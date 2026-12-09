package ro.rentalplatform.verification;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import ro.rentalplatform.common.exception.BadRequestException;
import ro.rentalplatform.common.exception.ConflictException;
import ro.rentalplatform.listing.service.ListingVerificationService;
import ro.rentalplatform.security.CurrentUserProvider;
import ro.rentalplatform.storage.privatefile.PrivateDocumentStorage;
import ro.rentalplatform.user.dto.UserDto;
import ro.rentalplatform.user.service.UserService;
import ro.rentalplatform.verification.config.VerificationProperties;
import ro.rentalplatform.verification.domain.AuditAction;
import ro.rentalplatform.verification.domain.DocumentKind;
import ro.rentalplatform.verification.domain.RejectionReason;
import ro.rentalplatform.verification.domain.VerificationDocument;
import ro.rentalplatform.verification.domain.VerificationRequest;
import ro.rentalplatform.verification.domain.VerificationStatus;
import ro.rentalplatform.verification.domain.VerificationType;
import ro.rentalplatform.verification.dto.ApproveVerificationRequest;
import ro.rentalplatform.verification.dto.RejectVerificationRequest;
import ro.rentalplatform.verification.dto.RevokeVerificationRequest;
import ro.rentalplatform.verification.event.VerificationDecidedEvent;
import ro.rentalplatform.verification.mapper.VerificationMapper;
import ro.rentalplatform.verification.repository.VerificationAuditRepository;
import ro.rentalplatform.verification.repository.VerificationDocumentRepository;
import ro.rentalplatform.verification.repository.VerificationRequestRepository;
import ro.rentalplatform.verification.service.CadastralNumberGuard;
import ro.rentalplatform.verification.service.VerificationAuditLogger;
import ro.rentalplatform.verification.service.VerificationDecisionServiceImpl;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VerificationDecisionServiceImplTest {

    private static final Instant NOW = Instant.parse("2026-12-09T18:00:00Z");
    private static final Long ADMIN_ID = 1L;
    private static final Long USER_ID = 10L;
    private static final Long LISTING_ID = 20L;
    private static final Long REQUEST_ID = 30L;

    @Mock
    private VerificationRequestRepository requestRepository;
    @Mock
    private VerificationDocumentRepository documentRepository;
    @Mock
    private VerificationAuditRepository auditRepository;
    @Mock
    private PrivateDocumentStorage documentStorage;
    @Mock
    private VerificationAuditLogger auditLogger;
    @Mock
    private UserService userService;
    @Mock
    private ListingVerificationService listingVerificationService;
    @Mock
    private CurrentUserProvider currentUserProvider;
    @Mock
    private ApplicationEventPublisher eventPublisher;

    private VerificationDecisionServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new VerificationDecisionServiceImpl(
                requestRepository,
                documentRepository,
                auditRepository,
                documentStorage,
                auditLogger,
                new CadastralNumberGuard(listingVerificationService),
                userService,
                listingVerificationService,
                currentUserProvider,
                new VerificationMapper(),
                new VerificationProperties(),
                eventPublisher,
                Clock.fixed(NOW, ZoneOffset.UTC)
        );
    }

    @Test
    void approvingIdentityMarksUserVerifiedDeletesDocsAndPublishesEvent() {
        VerificationRequest req = pendingRequest(VerificationType.IDENTITY, null);
        VerificationDocument doc = VerificationDocument.builder()
                .id(5L).requestId(REQUEST_ID).kind(DocumentKind.ID_FRONT)
                .contentType("image/jpeg").storageRef("f1.enc").expiresAt(NOW)
                .build();
        when(requestRepository.findById(REQUEST_ID)).thenReturn(Optional.of(req));
        when(currentUserProvider.getCurrentUserId()).thenReturn(Optional.of(ADMIN_ID));
        when(userService.getById(USER_ID)).thenReturn(
                new UserDto(USER_ID, "ion@test.ro", "Ion", "Pop", null, null, null, "LANDLORD", "ACTIVE")
        );
        when(documentRepository.findByRequestIdOrderByIdAsc(REQUEST_ID)).thenReturn(List.of(doc));

        service.approve(REQUEST_ID, null);

        assertEquals(VerificationStatus.APPROVED, req.getStatus());
        verify(userService).markIdentityVerified(USER_ID, NOW, "Ion Pop");
        verify(documentStorage).delete("f1.enc");
        verify(documentRepository).deleteAll(List.of(doc));
        verify(auditLogger).log(REQUEST_ID, ADMIN_ID, AuditAction.APPROVED);
        verify(auditLogger).log(REQUEST_ID, ADMIN_ID, AuditAction.DOCUMENTS_DELETED);

        ArgumentCaptor<VerificationDecidedEvent> eventCaptor = ArgumentCaptor.forClass(VerificationDecidedEvent.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());
        assertEquals(VerificationDecidedEvent.Decision.APPROVED, eventCaptor.getValue().decision());
    }

    @Test
    void approvingPropertyRequiresCadastralNumberAndRejectsDuplicates() {
        VerificationRequest req = pendingRequest(VerificationType.PROPERTY, LISTING_ID);
        when(requestRepository.findById(REQUEST_ID)).thenReturn(Optional.of(req));
        when(currentUserProvider.getCurrentUserId()).thenReturn(Optional.of(ADMIN_ID));

        assertThrows(BadRequestException.class, () ->
                service.approve(REQUEST_ID, new ApproveVerificationRequest("   "))
        );

        when(listingVerificationService.existsVerifiedCadastralOnOtherListing("12345-c1", LISTING_ID)).thenReturn(true);
        assertThrows(ConflictException.class, () ->
                service.approve(REQUEST_ID, new ApproveVerificationRequest(" 12345-C1 "))
        );
    }

    @Test
    void rejectingRequestStoresReasonAndDeletesDocs() {
        VerificationRequest req = pendingRequest(VerificationType.IDENTITY, null);
        when(requestRepository.findById(REQUEST_ID)).thenReturn(Optional.of(req));
        when(currentUserProvider.getCurrentUserId()).thenReturn(Optional.of(ADMIN_ID));
        when(documentRepository.findByRequestIdOrderByIdAsc(REQUEST_ID)).thenReturn(List.of());

        service.reject(REQUEST_ID, new RejectVerificationRequest(RejectionReason.ILLEGIBLE, "Poză neclară"));

        assertEquals(VerificationStatus.REJECTED, req.getStatus());
        assertEquals(RejectionReason.ILLEGIBLE, req.getRejectionReason());
        assertEquals("Poză neclară", req.getAdminComment());
        verify(auditLogger).log(REQUEST_ID, ADMIN_ID, AuditAction.REJECTED);
    }

    @Test
    void revokingApprovedRequestClearsVerificationColumns() {
        VerificationRequest req = pendingRequest(VerificationType.PROPERTY, LISTING_ID);
        req.setStatus(VerificationStatus.APPROVED);
        when(requestRepository.findById(REQUEST_ID)).thenReturn(Optional.of(req));
        when(currentUserProvider.getCurrentUserId()).thenReturn(Optional.of(ADMIN_ID));
        when(documentRepository.findByRequestIdOrderByIdAsc(REQUEST_ID)).thenReturn(List.of());

        service.revoke(REQUEST_ID, new RevokeVerificationRequest("Extras expirat"));

        assertEquals(VerificationStatus.REVOKED, req.getStatus());
        assertEquals("Extras expirat", req.getAdminComment());
        verify(listingVerificationService).clearPropertyVerification(LISTING_ID);
        verify(auditLogger).log(eq(REQUEST_ID), eq(ADMIN_ID), eq(AuditAction.REVOKED));
    }

    private static VerificationRequest pendingRequest(VerificationType type, Long listingId) {
        return VerificationRequest.builder()
                .id(REQUEST_ID)
                .userId(USER_ID)
                .listingId(listingId)
                .type(type)
                .status(VerificationStatus.PENDING)
                .createdAt(NOW)
                .build();
    }
}
