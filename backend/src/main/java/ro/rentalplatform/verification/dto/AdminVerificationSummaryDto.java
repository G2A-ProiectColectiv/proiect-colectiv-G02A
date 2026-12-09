package ro.rentalplatform.verification.dto;

import ro.rentalplatform.verification.domain.VerificationStatus;
import ro.rentalplatform.verification.domain.VerificationType;

import java.time.Instant;

/** Rând din tabelul cererilor de verificare al administratorului. */
public record AdminVerificationSummaryDto(
        Long id,
        VerificationType type,
        VerificationStatus status,
        ApplicantDto applicant,
        Long listingId,
        String listingTitle,
        Instant createdAt
) {

    public record ApplicantDto(
            Long id,
            String firstName,
            String lastName,
            String email
    ) {
    }
}
