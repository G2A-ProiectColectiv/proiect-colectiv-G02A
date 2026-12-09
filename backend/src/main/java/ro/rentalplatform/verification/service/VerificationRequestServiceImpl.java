package ro.rentalplatform.verification.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ro.rentalplatform.common.exception.BadRequestException;
import ro.rentalplatform.common.exception.ConflictException;
import ro.rentalplatform.common.exception.FieldErrorDto;
import ro.rentalplatform.common.exception.ForbiddenOperationException;
import ro.rentalplatform.common.exception.NotFoundException;
import ro.rentalplatform.listing.domain.ListingStatus;
import ro.rentalplatform.listing.dto.ListingVerificationView;
import ro.rentalplatform.listing.service.ListingVerificationService;
import ro.rentalplatform.location.exception.TooManyRequestsException;
import ro.rentalplatform.security.CurrentUserProvider;
import ro.rentalplatform.storage.privatefile.DocumentContentValidator;
import ro.rentalplatform.storage.privatefile.PrivateDocumentStorage;
import ro.rentalplatform.verification.config.VerificationProperties;
import ro.rentalplatform.verification.domain.AuditAction;
import ro.rentalplatform.verification.domain.DocumentKind;
import ro.rentalplatform.verification.domain.VerificationDocument;
import ro.rentalplatform.verification.domain.VerificationRequest;
import ro.rentalplatform.verification.domain.VerificationStatus;
import ro.rentalplatform.verification.domain.VerificationType;
import ro.rentalplatform.verification.dto.MyVerificationDto;
import ro.rentalplatform.verification.dto.VerificationStatusDto;
import ro.rentalplatform.verification.mapper.VerificationMapper;
import ro.rentalplatform.verification.repository.VerificationDocumentRepository;
import ro.rentalplatform.verification.repository.VerificationRequestRepository;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class VerificationRequestServiceImpl implements VerificationRequestService {

    private static final List<VerificationStatus> BLOCKING_STATUSES =
            List.of(VerificationStatus.PENDING, VerificationStatus.APPROVED);

    private final VerificationRequestRepository requestRepository;
    private final VerificationDocumentRepository documentRepository;
    private final DocumentContentValidator documentValidator;
    private final PrivateDocumentStorage documentStorage;
    private final VerificationAuditLogger auditLogger;
    private final ListingVerificationService listingVerificationService;
    private final CurrentUserProvider currentUserProvider;
    private final VerificationMapper verificationMapper;
    private final VerificationProperties properties;
    private final Clock clock;

    public VerificationRequestServiceImpl(VerificationRequestRepository requestRepository,
                                          VerificationDocumentRepository documentRepository,
                                          DocumentContentValidator documentValidator,
                                          PrivateDocumentStorage documentStorage,
                                          VerificationAuditLogger auditLogger,
                                          ListingVerificationService listingVerificationService,
                                          CurrentUserProvider currentUserProvider,
                                          VerificationMapper verificationMapper,
                                          VerificationProperties properties,
                                          Clock clock) {
        this.requestRepository = requestRepository;
        this.documentRepository = documentRepository;
        this.documentValidator = documentValidator;
        this.documentStorage = documentStorage;
        this.auditLogger = auditLogger;
        this.listingVerificationService = listingVerificationService;
        this.currentUserProvider = currentUserProvider;
        this.verificationMapper = verificationMapper;
        this.properties = properties;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void submitIdentity(MultipartFile idFront, MultipartFile idBack, boolean consent) {
        if (!consent) {
            throw new BadRequestException(
                    "Trebuie să îți exprimi consimțământul pentru prelucrarea documentelor.",
                    List.of(new FieldErrorDto("consent", "Consimțământul este obligatoriu."))
            );
        }

        Long userId = requireCurrentUserId();
        if (requestRepository.existsByUserIdAndTypeAndStatusIn(
                userId, VerificationType.IDENTITY, BLOCKING_STATUSES)) {
            throw new ConflictException("Ai deja o verificare a identității activă sau în așteptare.");
        }

        Instant now = clock.instant();
        Instant windowStart = now.minus(Duration.ofDays(properties.getSubmissionWindowDays()));
        long recentSubmissions = requestRepository.countByUserIdAndTypeAndCreatedAtAfter(
                userId, VerificationType.IDENTITY, windowStart
        );
        if (recentSubmissions >= properties.getMaxSubmissionsPerWindow()) {
            throw new TooManyRequestsException(
                    "Ai atins limita de " + properties.getMaxSubmissionsPerWindow()
                            + " depuneri în ultimele " + properties.getSubmissionWindowDays() + " de zile."
            );
        }

        DocumentContentValidator.ValidatedDocument front = documentValidator.validate(idFront);
        DocumentContentValidator.ValidatedDocument back = documentValidator.validate(idBack);

        List<String> storedRefs = new ArrayList<>();
        try {
            String frontRef = documentStorage.store(front.bytes());
            storedRefs.add(frontRef);
            String backRef = documentStorage.store(back.bytes());
            storedRefs.add(backRef);

            VerificationRequest request = requestRepository.save(VerificationRequest.builder()
                    .userId(userId)
                    .type(VerificationType.IDENTITY)
                    .status(VerificationStatus.PENDING)
                    .consentGivenAt(now)
                    .createdAt(now)
                    .build());

            Instant docExpiresAt = now.plus(Duration.ofDays(properties.getDocumentRetentionDays()));
            documentRepository.saveAll(List.of(
                    VerificationDocument.builder()
                            .requestId(request.getId())
                            .kind(DocumentKind.ID_FRONT)
                            .contentType(front.contentType())
                            .storageRef(frontRef)
                            .expiresAt(docExpiresAt)
                            .build(),
                    VerificationDocument.builder()
                            .requestId(request.getId())
                            .kind(DocumentKind.ID_BACK)
                            .contentType(back.contentType())
                            .storageRef(backRef)
                            .expiresAt(docExpiresAt)
                            .build()
            ));

            auditLogger.log(request.getId(), userId, AuditAction.SUBMITTED);
        } catch (RuntimeException ex) {
            storedRefs.forEach(this::safeDeleteStoredFile);
            throw ex;
        }
    }

    @Override
    @Transactional
    public void submitProperty(Long listingId, MultipartFile landRegistry) {
        Long userId = requireCurrentUserId();

        ListingVerificationView listing = listingVerificationService.findVerificationView(listingId)
                .filter(view -> view.status() != ListingStatus.DELETED)
                .orElseThrow(() -> new NotFoundException("Anunțul nu a fost găsit."));
        if (!userId.equals(listing.landlordId())) {
            throw new ForbiddenOperationException("Poți trimite documente doar pentru anunțurile tale.");
        }

        if (!requestRepository.existsByUserIdAndTypeAndStatusIn(
                userId, VerificationType.IDENTITY, List.of(VerificationStatus.APPROVED))) {
            throw new ConflictException(
                    "Trebuie să ai identitatea verificată înainte de a verifica proprietatea."
            );
        }

        if (requestRepository.existsByListingIdAndTypeAndStatusIn(
                listingId, VerificationType.PROPERTY, BLOCKING_STATUSES)) {
            throw new ConflictException("Acest anunț are deja o verificare activă sau în așteptare.");
        }

        Instant now = clock.instant();
        Instant windowStart = now.minus(Duration.ofDays(properties.getSubmissionWindowDays()));
        long recentSubmissions = requestRepository.countByListingIdAndTypeAndCreatedAtAfter(
                listingId, VerificationType.PROPERTY, windowStart
        );
        if (recentSubmissions >= properties.getMaxSubmissionsPerWindow()) {
            throw new TooManyRequestsException(
                    "Ai atins limita de " + properties.getMaxSubmissionsPerWindow()
                            + " depuneri în ultimele " + properties.getSubmissionWindowDays() + " de zile."
            );
        }

        DocumentContentValidator.ValidatedDocument doc = documentValidator.validate(landRegistry);
        String storedRef = null;
        try {
            storedRef = documentStorage.store(doc.bytes());

            VerificationRequest request = requestRepository.save(VerificationRequest.builder()
                    .userId(userId)
                    .listingId(listingId)
                    .type(VerificationType.PROPERTY)
                    .status(VerificationStatus.PENDING)
                    .createdAt(now)
                    .build());

            Instant docExpiresAt = now.plus(Duration.ofDays(properties.getDocumentRetentionDays()));
            documentRepository.save(VerificationDocument.builder()
                    .requestId(request.getId())
                    .kind(DocumentKind.LAND_REGISTRY)
                    .contentType(doc.contentType())
                    .storageRef(storedRef)
                    .expiresAt(docExpiresAt)
                    .build());

            auditLogger.log(request.getId(), userId, AuditAction.SUBMITTED);
        } catch (RuntimeException ex) {
            safeDeleteStoredFile(storedRef);
            throw ex;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public MyVerificationDto getMyVerification() {
        Long userId = requireCurrentUserId();

        VerificationRequest latestIdentity = requestRepository
                .findTopByUserIdAndTypeOrderByCreatedAtDescIdDesc(userId, VerificationType.IDENTITY)
                .orElse(null);

        VerificationStatusDto identityDto = latestIdentity != null
                ? verificationMapper.toStatusDto(latestIdentity, nextStepForIdentity(latestIdentity.getStatus()))
                : verificationMapper.notSubmitted(
                        VerificationType.IDENTITY,
                        null,
                        "Încarcă fotografiile cărții de identitate (față și verso)."
                );

        boolean identityApproved = latestIdentity != null
                && latestIdentity.getStatus() == VerificationStatus.APPROVED;

        List<ListingVerificationView> ownedListings =
                listingVerificationService.findVerificationViewsByLandlord(userId);
        List<Long> listingIds = ownedListings.stream().map(ListingVerificationView::id).toList();

        Map<Long, VerificationRequest> latestByListing = new LinkedHashMap<>();
        if (!listingIds.isEmpty()) {
            for (VerificationRequest req : requestRepository.findByListingIdInOrderByCreatedAtDescIdDesc(listingIds)) {
                if (req.getListingId() != null) {
                    latestByListing.putIfAbsent(req.getListingId(), req);
                }
            }
        }

        List<VerificationStatusDto> propertyDtos = ownedListings.stream()
                .map(listing -> {
                    VerificationRequest req = latestByListing.get(listing.id());
                    if (req != null) {
                        return verificationMapper.toStatusDto(
                                req,
                                nextStepForProperty(req.getStatus(), identityApproved)
                        );
                    }
                    return verificationMapper.notSubmitted(
                            VerificationType.PROPERTY,
                            listing.id(),
                            nextStepForProperty(VerificationStatus.NOT_SUBMITTED, identityApproved)
                    );
                })
                .toList();

        return new MyVerificationDto(identityDto, propertyDtos);
    }

    @Override
    @Transactional
    public void deleteOwnDocuments(Long verificationId) {
        Long userId = requireCurrentUserId();
        VerificationRequest request = requestRepository.findById(verificationId)
                .orElseThrow(() -> new NotFoundException("Cererea de verificare nu a fost găsită."));

        if (!userId.equals(request.getUserId())) {
            throw new ForbiddenOperationException("Nu ai permisiunea de a șterge aceste documente.");
        }

        List<VerificationDocument> docs = documentRepository.findByRequestIdOrderByIdAsc(verificationId);
        if (!docs.isEmpty()) {
            for (VerificationDocument doc : docs) {
                documentStorage.delete(doc.getStorageRef());
            }
            documentRepository.deleteAll(docs);
            auditLogger.log(verificationId, userId, AuditAction.DOCUMENTS_DELETED);
        }

        if (request.getStatus() == VerificationStatus.PENDING) {
            request.setStatus(VerificationStatus.REVOKED);
            request.setAdminComment("Documente șterse de proprietar.");
            request.setDecidedAt(clock.instant());
            requestRepository.save(request);
        }
    }

    private Long requireCurrentUserId() {
        return currentUserProvider.getCurrentUserId()
                .orElseThrow(() -> new NotFoundException("Utilizatorul nu a fost găsit."));
    }

    private void safeDeleteStoredFile(String storageRef) {
        if (storageRef == null) {
            return;
        }
        try {
            documentStorage.delete(storageRef);
        } catch (RuntimeException ignored) {
            // curățare best-effort la rollback
        }
    }

    private static String nextStepForIdentity(VerificationStatus status) {
        return switch (status) {
            case NOT_SUBMITTED -> "Încarcă fotografiile cărții de identitate (față și verso).";
            case PENDING -> "Cererea este în curs de analiză de către un administrator.";
            case APPROVED -> "Identitatea ta este verificată. Poți verifica anunțurile tale.";
            case REJECTED -> "Verifică motivul respingerii și retrimite documentele.";
            case REVOKED -> "Identitatea a fost retrasă. Retrimite documentele pentru o nouă verificare.";
        };
    }

    private static String nextStepForProperty(VerificationStatus status, boolean identityApproved) {
        if (!identityApproved && status != VerificationStatus.APPROVED) {
            return "Verifică mai întâi identitatea.";
        }
        return switch (status) {
            case NOT_SUBMITTED -> "Încarcă extrasul de carte funciară.";
            case PENDING -> "Cererea este în curs de analiză de către un administrator.";
            case APPROVED -> "Proprietatea este verificată.";
            case REJECTED -> "Verifică motivul respingerii și retrimite extrasul de carte funciară.";
            case REVOKED -> "Verificarea a fost retrasă. Retrimite documentul pentru reluare.";
        };
    }
}
