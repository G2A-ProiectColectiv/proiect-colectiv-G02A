package ro.rentalplatform.verification.service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.rentalplatform.common.dto.PageResponse;
import ro.rentalplatform.common.exception.ConflictException;
import ro.rentalplatform.common.exception.NotFoundException;
import ro.rentalplatform.listing.dto.ListingVerificationView;
import ro.rentalplatform.listing.service.ListingVerificationService;
import ro.rentalplatform.security.CurrentUserProvider;
import ro.rentalplatform.storage.privatefile.PrivateDocumentStorage;
import ro.rentalplatform.user.dto.UserDto;
import ro.rentalplatform.user.service.UserService;
import ro.rentalplatform.verification.config.VerificationProperties;
import ro.rentalplatform.verification.domain.AuditAction;
import ro.rentalplatform.verification.domain.VerificationDocument;
import ro.rentalplatform.verification.domain.VerificationRequest;
import ro.rentalplatform.verification.domain.VerificationStatus;
import ro.rentalplatform.verification.domain.VerificationType;
import ro.rentalplatform.verification.dto.AdminVerificationDetailsDto;
import ro.rentalplatform.verification.dto.AdminVerificationSummaryDto;
import ro.rentalplatform.verification.dto.ApproveVerificationRequest;
import ro.rentalplatform.verification.dto.RejectVerificationRequest;
import ro.rentalplatform.verification.dto.RevokeVerificationRequest;
import ro.rentalplatform.verification.event.VerificationDecidedEvent;
import ro.rentalplatform.verification.mapper.VerificationMapper;
import ro.rentalplatform.verification.repository.VerificationAuditRepository;
import ro.rentalplatform.verification.repository.VerificationDocumentRepository;
import ro.rentalplatform.verification.repository.VerificationRequestRepository;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class VerificationDecisionServiceImpl implements VerificationDecisionService {

    private final VerificationRequestRepository requestRepository;
    private final VerificationDocumentRepository documentRepository;
    private final VerificationAuditRepository auditRepository;
    private final PrivateDocumentStorage documentStorage;
    private final VerificationAuditLogger auditLogger;
    private final CadastralNumberGuard cadastralNumberGuard;
    private final UserService userService;
    private final ListingVerificationService listingVerificationService;
    private final CurrentUserProvider currentUserProvider;
    private final VerificationMapper verificationMapper;
    private final VerificationProperties properties;
    private final ApplicationEventPublisher eventPublisher;
    private final Clock clock;

    public VerificationDecisionServiceImpl(VerificationRequestRepository requestRepository,
                                           VerificationDocumentRepository documentRepository,
                                           VerificationAuditRepository auditRepository,
                                           PrivateDocumentStorage documentStorage,
                                           VerificationAuditLogger auditLogger,
                                           CadastralNumberGuard cadastralNumberGuard,
                                           UserService userService,
                                           ListingVerificationService listingVerificationService,
                                           CurrentUserProvider currentUserProvider,
                                           VerificationMapper verificationMapper,
                                           VerificationProperties properties,
                                           ApplicationEventPublisher eventPublisher,
                                           Clock clock) {
        this.requestRepository = requestRepository;
        this.documentRepository = documentRepository;
        this.auditRepository = auditRepository;
        this.documentStorage = documentStorage;
        this.auditLogger = auditLogger;
        this.cadastralNumberGuard = cadastralNumberGuard;
        this.userService = userService;
        this.listingVerificationService = listingVerificationService;
        this.currentUserProvider = currentUserProvider;
        this.verificationMapper = verificationMapper;
        this.properties = properties;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AdminVerificationSummaryDto> search(
            VerificationType type,
            VerificationStatus status,
            Pageable pageable
    ) {
        Page<VerificationRequest> page = requestRepository.findAllForAdmin(type, status, pageable);
        List<VerificationRequest> requests = page.getContent();

        Set<Long> userIds = requests.stream().map(VerificationRequest::getUserId).collect(Collectors.toSet());
        Map<Long, UserDto> usersById = userService.findByIds(userIds).stream()
                .collect(Collectors.toMap(UserDto::id, Function.identity()));

        Set<Long> listingIds = requests.stream()
                .map(VerificationRequest::getListingId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, ListingVerificationView> listingsById =
                listingVerificationService.findVerificationViews(listingIds);

        List<AdminVerificationSummaryDto> items = requests.stream()
            .map(req -> toSummary(
                req,
                usersById.get(req.getUserId()),
                req.getListingId() != null ? listingsById.get(req.getListingId()) : null))
            .toList();

        return new PageResponse<>(
                items,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public AdminVerificationDetailsDto getDetails(Long id) {
        VerificationRequest request = findOrThrow(id);
        UserDto applicant = userService.getById(request.getUserId());

        ListingVerificationView listingView = request.getListingId() != null
                ? listingVerificationService.findVerificationView(request.getListingId()).orElse(null)
                : null;

        AdminVerificationDetailsDto.ListingInfoDto listingInfo = listingView != null
                ? new AdminVerificationDetailsDto.ListingInfoDto(
                        listingView.id(),
                        listingView.title(),
                        listingView.address(),
                        listingView.city(),
                        listingView.propertyType() != null ? listingView.propertyType().name() : null
                )
                : null;

        List<AdminVerificationDetailsDto.DocumentDto> docs = documentRepository
                .findByRequestIdOrderByIdAsc(id)
                .stream()
                .map(verificationMapper::toDocumentDto)
                .toList();

        List<AdminVerificationDetailsDto.AuditEntryDto> auditEntries = auditRepository
                .findByRequestIdOrderByCreatedAtAscIdAsc(id)
                .stream()
                .map(verificationMapper::toAuditEntryDto)
                .toList();

        return new AdminVerificationDetailsDto(
                request.getId(),
                request.getType(),
                request.getStatus(),
                toApplicant(applicant, request.getUserId()),
                request.getListingId(),
                listingView != null ? listingView.title() : null,
                request.getCreatedAt(),
                listingInfo,
                docs,
                auditEntries,
                request.getRejectionReason(),
                request.getAdminComment(),
                request.getConsentGivenAt(),
                request.getDecidedBy(),
                request.getDecidedAt(),
                request.getExpiresAt(),
                request.getCadastralNumber()
        );
    }

    @Override
    @Transactional
    public void approve(Long id, ApproveVerificationRequest approveRequest) {
        VerificationRequest request = findOrThrow(id);
        if (request.getStatus() != VerificationStatus.PENDING) {
            throw new ConflictException("Doar cererile în așteptare pot fi aprobate.");
        }

        Long adminId = requireAdminId();
        Instant now = clock.instant();
        Instant expiresAt = ZonedDateTime.ofInstant(now, ZoneOffset.UTC)
                .plusMonths(properties.getValidityMonths())
                .toInstant();

        if (request.getType() == VerificationType.IDENTITY) {
            UserDto user = userService.getById(request.getUserId());
            String verifiedName = (user.firstName() + " " + user.lastName()).trim();
            userService.markIdentityVerified(user.id(), now, verifiedName);
        } else {
            Long listingId = request.getListingId();
            if (listingId == null) {
                throw new ConflictException("Cererea de proprietate nu este asociată unui anunț.");
            }
            String rawCadastral = approveRequest != null ? approveRequest.cadastralNumber() : null;
            String normalizedCadastral = cadastralNumberGuard.validateAndNormalize(rawCadastral, listingId);
            request.setCadastralNumber(normalizedCadastral);
            try {
                listingVerificationService.markPropertyVerified(listingId, now, normalizedCadastral);
            } catch (DataIntegrityViolationException ex) {
                throw new ConflictException(
                        "Acest număr cadastral este deja asociat unui alt anunț verificat."
                );
            }
        }

        request.setStatus(VerificationStatus.APPROVED);
        request.setRejectionReason(null);
        request.setAdminComment(null);
        request.setDecidedBy(adminId);
        request.setDecidedAt(now);
        request.setExpiresAt(expiresAt);
        requestRepository.save(request);

        auditLogger.log(request.getId(), adminId, AuditAction.APPROVED);
        deleteDocumentsAfterDecision(request.getId(), adminId);

        eventPublisher.publishEvent(new VerificationDecidedEvent(
                request.getUserId(),
                request.getType(),
                request.getListingId(),
                VerificationDecidedEvent.Decision.APPROVED,
                null,
                null,
                expiresAt
        ));
    }

    @Override
    @Transactional
    public void reject(Long id, RejectVerificationRequest rejectRequest) {
        VerificationRequest request = findOrThrow(id);
        if (request.getStatus() != VerificationStatus.PENDING) {
            throw new ConflictException("Doar cererile în așteptare pot fi respinse.");
        }

        Long adminId = requireAdminId();
        Instant now = clock.instant();
        String comment = blankToNull(rejectRequest.comment());

        request.setStatus(VerificationStatus.REJECTED);
        request.setRejectionReason(rejectRequest.reason());
        request.setAdminComment(comment);
        request.setDecidedBy(adminId);
        request.setDecidedAt(now);
        requestRepository.save(request);

        auditLogger.log(request.getId(), adminId, AuditAction.REJECTED);
        deleteDocumentsAfterDecision(request.getId(), adminId);

        eventPublisher.publishEvent(new VerificationDecidedEvent(
                request.getUserId(),
                request.getType(),
                request.getListingId(),
                VerificationDecidedEvent.Decision.REJECTED,
                rejectRequest.reason(),
                comment,
                null
        ));
    }

    @Override
    @Transactional
    public void revoke(Long id, RevokeVerificationRequest revokeRequest) {
        VerificationRequest request = findOrThrow(id);
        if (request.getStatus() != VerificationStatus.APPROVED) {
            throw new ConflictException("Doar verificările aprobate pot fi retrase.");
        }

        Long adminId = requireAdminId();
        Instant now = clock.instant();
        String comment = revokeRequest.comment().trim();

        request.setStatus(VerificationStatus.REVOKED);
        request.setAdminComment(comment);
        request.setDecidedBy(adminId);
        request.setDecidedAt(now);
        requestRepository.save(request);

        if (request.getType() == VerificationType.IDENTITY) {
            userService.clearIdentityVerification(request.getUserId());
        } else if (request.getListingId() != null) {
            listingVerificationService.clearPropertyVerification(request.getListingId());
        }

        auditLogger.log(request.getId(), adminId, AuditAction.REVOKED);
        deleteDocumentsAfterDecision(request.getId(), adminId);

        eventPublisher.publishEvent(new VerificationDecidedEvent(
                request.getUserId(),
                request.getType(),
                request.getListingId(),
                VerificationDecidedEvent.Decision.REVOKED,
                null,
                comment,
                null
        ));
    }

    private void deleteDocumentsAfterDecision(Long requestId, Long adminId) {
        List<VerificationDocument> docs = documentRepository.findByRequestIdOrderByIdAsc(requestId);
        if (docs.isEmpty()) {
            return;
        }
        for (VerificationDocument doc : docs) {
            documentStorage.delete(doc.getStorageRef());
        }
        documentRepository.deleteAll(docs);
        auditLogger.log(requestId, adminId, AuditAction.DOCUMENTS_DELETED);
    }

    private VerificationRequest findOrThrow(Long id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Cererea de verificare nu a fost găsită."));
    }

    private Long requireAdminId() {
        return currentUserProvider.getCurrentUserId()
                .orElseThrow(() -> new NotFoundException("Administratorul nu a fost găsit."));
    }

    private static AdminVerificationSummaryDto toSummary(
            VerificationRequest req,
            UserDto user,
            ListingVerificationView listing
    ) {
        return new AdminVerificationSummaryDto(
                req.getId(),
                req.getType(),
                req.getStatus(),
                toApplicant(user, req.getUserId()),
                req.getListingId(),
                listing != null ? listing.title() : null,
                req.getCreatedAt()
        );
    }

    private static AdminVerificationSummaryDto.ApplicantDto toApplicant(UserDto user, Long fallbackId) {
        if (user == null) {
            return new AdminVerificationSummaryDto.ApplicantDto(fallbackId, "Utilizator", "șters", "");
        }
        return new AdminVerificationSummaryDto.ApplicantDto(
                user.id(),
                user.firstName(),
                user.lastName(),
                user.email()
        );
    }

    private static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
