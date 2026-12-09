package ro.rentalplatform.verification.dto;

import ro.rentalplatform.verification.domain.VerificationStatus;

/** Starea badge-urilor de verificare pentru anunțuri și pentru „Anunțurile mele” (BADGE-01…BADGE-05). */
public record VerificationBadgeDto(
        boolean identityVerified,
        boolean propertyVerified,
        VerificationStatus status,
        String message,
        String revocationReason,
        String nextStep
) {
}
