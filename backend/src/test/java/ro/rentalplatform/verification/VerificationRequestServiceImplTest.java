package ro.rentalplatform.verification;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import ro.rentalplatform.common.exception.BadRequestException;
import ro.rentalplatform.common.exception.ConflictException;
import ro.rentalplatform.listing.domain.ListingStatus;
import ro.rentalplatform.listing.domain.PropertyType;
import ro.rentalplatform.listing.dto.ListingVerificationView;
import ro.rentalplatform.listing.service.ListingVerificationService;
import ro.rentalplatform.location.exception.TooManyRequestsException;
import ro.rentalplatform.security.CurrentUserProvider;
import ro.rentalplatform.storage.privatefile.DocumentContentValidator;
import ro.rentalplatform.storage.privatefile.PrivateDocumentStorage;
import ro.rentalplatform.storage.privatefile.PrivateStorageProperties;
import ro.rentalplatform.verification.config.VerificationProperties;
import ro.rentalplatform.verification.domain.AuditAction;
import ro.rentalplatform.verification.domain.VerificationDocument;
import ro.rentalplatform.verification.domain.VerificationRequest;
import ro.rentalplatform.verification.domain.VerificationStatus;
import ro.rentalplatform.verification.domain.VerificationType;
import ro.rentalplatform.verification.mapper.VerificationMapper;
import ro.rentalplatform.verification.repository.VerificationDocumentRepository;
import ro.rentalplatform.verification.repository.VerificationRequestRepository;
import ro.rentalplatform.verification.service.VerificationAuditLogger;
import ro.rentalplatform.verification.service.VerificationRequestServiceImpl;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VerificationRequestServiceImplTest {

    private static final Instant NOW = Instant.parse("2026-12-09T18:00:00Z");
    private static final Long USER_ID = 10L;
    private static final Long LISTING_ID = 50L;

    @Mock
    private VerificationRequestRepository requestRepository;
    @Mock
    private VerificationDocumentRepository documentRepository;
    @Mock
    private PrivateDocumentStorage documentStorage;
    @Mock
    private VerificationAuditLogger auditLogger;
    @Mock
    private ListingVerificationService listingVerificationService;
    @Mock
    private CurrentUserProvider currentUserProvider;

    private VerificationRequestServiceImpl service;

    @BeforeEach
    void setUp() {
        PrivateStorageProperties storageProps = new PrivateStorageProperties();
        DocumentContentValidator validator = new DocumentContentValidator(storageProps);
        VerificationProperties properties = new VerificationProperties();
        service = new VerificationRequestServiceImpl(
                requestRepository,
                documentRepository,
                validator,
                documentStorage,
                auditLogger,
                listingVerificationService,
                currentUserProvider,
                new VerificationMapper(),
                properties,
                Clock.fixed(NOW, ZoneOffset.UTC)
        );
    }

    @Test
    void submitIdentityWithoutConsentThrowsBadRequest() {
        assertThrows(BadRequestException.class, () ->
                service.submitIdentity(validJpeg("front.jpg"), validJpeg("back.jpg"), false)
        );
    }

    @Test
    void submitPropertyWithoutApprovedIdentityThrowsConflict() {
        when(currentUserProvider.getCurrentUserId()).thenReturn(Optional.of(USER_ID));
        when(listingVerificationService.findVerificationView(LISTING_ID)).thenReturn(Optional.of(
                new ListingVerificationView(
                        LISTING_ID, USER_ID, "Apartament", "Str. 1", "București",
                        PropertyType.APARTMENT, ListingStatus.ACTIVE, null, null, false
                )
        ));
        when(requestRepository.existsByUserIdAndTypeAndStatusIn(
                USER_ID, VerificationType.IDENTITY, List.of(VerificationStatus.APPROVED)
        )).thenReturn(false);

        assertThrows(ConflictException.class, () ->
                service.submitProperty(LISTING_ID, validPdf("extras.pdf"))
        );
    }

    @Test
    void fourthIdentitySubmissionIn30DaysIsRefused() {
        when(currentUserProvider.getCurrentUserId()).thenReturn(Optional.of(USER_ID));
        when(requestRepository.existsByUserIdAndTypeAndStatusIn(
                eq(USER_ID), eq(VerificationType.IDENTITY), any()
        )).thenReturn(false);
        when(requestRepository.countByUserIdAndTypeAndCreatedAtAfter(
                eq(USER_ID), eq(VerificationType.IDENTITY), any()
        )).thenReturn(3L);

        assertThrows(TooManyRequestsException.class, () ->
                service.submitIdentity(validJpeg("front.jpg"), validJpeg("back.jpg"), true)
        );
    }

    @Test
    void validIdentitySubmissionStoresEncryptedDocsWith30DayRetentionAndLogsSubmit() {
        when(currentUserProvider.getCurrentUserId()).thenReturn(Optional.of(USER_ID));
        when(requestRepository.existsByUserIdAndTypeAndStatusIn(
                eq(USER_ID), eq(VerificationType.IDENTITY), any()
        )).thenReturn(false);
        when(requestRepository.countByUserIdAndTypeAndCreatedAtAfter(
                eq(USER_ID), eq(VerificationType.IDENTITY), any()
        )).thenReturn(0L);
        when(documentStorage.store(any())).thenReturn("doc-1.enc", "doc-2.enc");
        when(requestRepository.save(any())).thenAnswer(inv -> {
            VerificationRequest req = inv.getArgument(0);
            ReflectionTestUtils.setField(req, "id", 77L);
            return req;
        });

        service.submitIdentity(validJpeg("front.jpg"), validJpeg("back.jpg"), true);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<VerificationDocument>> docsCaptor = ArgumentCaptor.forClass(List.class);
        verify(documentRepository).saveAll(docsCaptor.capture());
        List<VerificationDocument> savedDocs = docsCaptor.getValue();
        assertEquals(2, savedDocs.size());
        assertEquals(NOW.plus(Duration.ofDays(30)), savedDocs.get(0).getExpiresAt());
        verify(auditLogger).log(77L, USER_ID, AuditAction.SUBMITTED);
    }

    private static MockMultipartFile validJpeg(String filename) {
        return new MockMultipartFile(
                "file", filename, "image/jpeg",
                new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0x00, 0x01}
        );
    }

    private static MockMultipartFile validPdf(String filename) {
        return new MockMultipartFile(
                "file", filename, "application/pdf",
                new byte[] {'%', 'P', 'D', 'F', '-', '1', '.', '4'}
        );
    }
}
