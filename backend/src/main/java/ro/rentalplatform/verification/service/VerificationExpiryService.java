package ro.rentalplatform.verification.service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.rentalplatform.listing.service.ListingVerificationService;
import ro.rentalplatform.user.service.UserService;
import ro.rentalplatform.verification.config.VerificationProperties;
import ro.rentalplatform.verification.domain.AuditAction;
import ro.rentalplatform.verification.domain.VerificationRequest;
import ro.rentalplatform.verification.domain.VerificationStatus;
import ro.rentalplatform.verification.domain.VerificationType;
import ro.rentalplatform.verification.event.VerificationDecidedEvent;
import ro.rentalplatform.verification.repository.VerificationRequestRepository;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

/** Anunță cu o lună înainte expirarea verificărilor și le expiră după 12 luni (VER-14). */
@Service
public class VerificationExpiryService {

    private final VerificationRequestRepository requestRepository;
    private final VerificationAuditLogger auditLogger;
    private final UserService userService;
    private final ListingVerificationService listingVerificationService;
    private final VerificationProperties properties;
    private final ApplicationEventPublisher eventPublisher;
    private final Clock clock;

    public VerificationExpiryService(VerificationRequestRepository requestRepository,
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

    @Transactional
    public void processExpiries() {
        Instant now = clock.instant();
        expirePastDue(now);
        warnExpiringSoon(now);
    }

    private void expirePastDue(Instant now) {
        List<VerificationRequest> expired = requestRepository.findByStatusAndExpiresAtBefore(
                VerificationStatus.APPROVED, now
        );
        if (expired.isEmpty()) {
            return;
        }

        for (VerificationRequest request : expired) {
            request.setStatus(VerificationStatus.REVOKED);
            request.setAdminComment("Verificarea a expirat după 12 luni.");
            request.setDecidedAt(now);
            if (request.getType() == VerificationType.IDENTITY) {
                userService.clearIdentityVerification(request.getUserId());
            } else if (request.getListingId() != null) {
                listingVerificationService.clearPropertyVerification(request.getListingId());
            }
        }
        requestRepository.saveAll(expired);

        for (VerificationRequest request : expired) {
            auditLogger.log(request.getId(), null, AuditAction.EXPIRED);
            eventPublisher.publishEvent(new VerificationDecidedEvent(
                    request.getUserId(),
                    request.getType(),
                    request.getListingId(),
                    VerificationDecidedEvent.Decision.EXPIRED,
                    null,
                    request.getAdminComment(),
                    request.getExpiresAt()
            ));
        }
    }

    private void warnExpiringSoon(Instant now) {
        Instant warningCutoff = now.plus(Duration.ofDays(properties.getExpiryWarningDays()));
        List<VerificationRequest> expiringSoon = requestRepository
                .findByStatusAndExpiryWarningSentAtIsNullAndExpiresAtBetween(
                        VerificationStatus.APPROVED, now, warningCutoff
                );
        if (expiringSoon.isEmpty()) {
            return;
        }

        for (VerificationRequest request : expiringSoon) {
            request.setExpiryWarningSentAt(now);
        }
        requestRepository.saveAll(expiringSoon);

        for (VerificationRequest request : expiringSoon) {
            eventPublisher.publishEvent(new VerificationDecidedEvent(
                    request.getUserId(),
                    request.getType(),
                    request.getListingId(),
                    VerificationDecidedEvent.Decision.EXPIRING_SOON,
                    null,
                    null,
                    request.getExpiresAt()
            ));
        }
    }
}
