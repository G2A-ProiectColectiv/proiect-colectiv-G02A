package ro.rentalplatform.verification.event;

import ro.rentalplatform.verification.domain.RejectionReason;
import ro.rentalplatform.verification.domain.VerificationType;

import java.time.Instant;

/** Publicat la aprobarea, respingerea, retragerea, anularea automată sau expirarea unei verificări (VER-11, VER-14). */
public record VerificationDecidedEvent(
        Long userId,
        VerificationType type,
        Long listingId,
        Decision decision,
        RejectionReason rejectionReason,
        String comment,
        Instant expiresAt
) {

    public enum Decision {
        APPROVED,
        REJECTED,
        REVOKED,
        AUTO_REVOKED,
        EXPIRED,
        EXPIRING_SOON
    }
}
