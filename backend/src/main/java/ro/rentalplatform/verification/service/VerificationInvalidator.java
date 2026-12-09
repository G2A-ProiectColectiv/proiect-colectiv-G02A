package ro.rentalplatform.verification.service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ro.rentalplatform.common.geo.DistanceCalculator;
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
import ro.rentalplatform.verification.event.VerificationDecidedEvent;
import ro.rentalplatform.verification.repository.VerificationRequestRepository;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

/**
 * Anulează automat verificările aprobate când datele esențiale se modifică:
 * schimbarea numelui, mutarea anunțului cu peste 100 m sau schimbarea tipului de proprietate (VER-13).
 */
@Component
public class VerificationInvalidator {

    private final VerificationRequestRepository requestRepository;
    private final VerificationAuditLogger auditLogger;
    private final UserService userService;
    private final ListingVerificationService listingVerificationService;
    private final VerificationProperties properties;
    private final ApplicationEventPublisher eventPublisher;
    private final Clock clock;

    public VerificationInvalidator(VerificationRequestRepository requestRepository,
                                   VerificationAuditLogger auditLogger,
                                   UserService userService,
                                   ListingVerificationService listingVerificationService,
                                   VerificationProperties properties,
                                   ApplicationEventPublisher eventPublisher,
                                   Clock clock) {
        this.requestRepository = requestRepository;
        this.auditLogger = auditLogger;
        this.userService = userService;
        this.listingVerificationService = listingVerificationService;
        this.properties = properties;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @EventListener
    @Transactional
    public void onUserNameChanged(UserNameChangedEvent event) {
        if (event.userId() == null) {
            return;
        }
        List<VerificationRequest> approved = requestRepository.findByUserIdAndTypeAndStatus(
                event.userId(), VerificationType.IDENTITY, VerificationStatus.APPROVED
        );
        if (approved.isEmpty()) {
            return;
        }

        String comment = "Numele contului a fost modificat.";
        Instant now = clock.instant();
        userService.clearIdentityVerification(event.userId());
        revokeRequests(approved, comment, now);
    }

    @EventListener
    @Transactional
    public void onListingCoordinatesChanged(ListingCoordinatesChangedEvent event) {
        if (event.listingId() == null) {
            return;
        }
        double distanceMeters = DistanceCalculator.distanceMeters(
                event.oldLatitude(), event.oldLongitude(),
                event.newLatitude(), event.newLongitude()
        );
        if (distanceMeters <= properties.getMaxCoordinateMoveMeters()) {
            return;
        }

        revokeApprovedProperty(
                event.listingId(),
                "Locația anunțului a fost modificată cu peste 100 m."
        );
    }

    @EventListener
    @Transactional
    public void onListingTypeChanged(ListingTypeChangedEvent event) {
        if (event.listingId() == null || event.oldType() == event.newType()) {
            return;
        }
        revokeApprovedProperty(
                event.listingId(),
                "Tipul proprietății a fost modificat."
        );
    }

    private void revokeApprovedProperty(Long listingId, String comment) {
        List<VerificationRequest> approved = requestRepository.findByListingIdAndTypeAndStatus(
                listingId, VerificationType.PROPERTY, VerificationStatus.APPROVED
        );
        if (approved.isEmpty()) {
            return;
        }

        Instant now = clock.instant();
        listingVerificationService.clearPropertyVerification(listingId);
        revokeRequests(approved, comment, now);
    }

    private void revokeRequests(List<VerificationRequest> approved, String comment, Instant now) {
        for (VerificationRequest request : approved) {
            request.setStatus(VerificationStatus.REVOKED);
            request.setAdminComment(comment);
            request.setDecidedAt(now);
        }
        requestRepository.saveAll(approved);

        for (VerificationRequest request : approved) {
            auditLogger.log(request.getId(), null, AuditAction.AUTO_REVOKED);
            eventPublisher.publishEvent(new VerificationDecidedEvent(
                    request.getUserId(),
                    request.getType(),
                    request.getListingId(),
                    VerificationDecidedEvent.Decision.AUTO_REVOKED,
                    null,
                    comment,
                    null
            ));
        }
    }
}
