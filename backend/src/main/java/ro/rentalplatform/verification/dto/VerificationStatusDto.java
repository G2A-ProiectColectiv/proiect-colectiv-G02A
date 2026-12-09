package ro.rentalplatform.verification.dto;

import ro.rentalplatform.verification.domain.RejectionReason;
import ro.rentalplatform.verification.domain.VerificationStatus;
import ro.rentalplatform.verification.domain.VerificationType;

import java.time.Instant;

/** Starea unei verificări pentru proprietar (VER-12). */
public record VerificationStatusDto(
        Long id,
        VerificationType type,
        VerificationStatus status,
        Long listingId,
        RejectionReason rejectionReason,
        String adminComment,
        Instant createdAt,
        Instant decidedAt,
        Instant expiresAt,
        String nextStep
) {
}
