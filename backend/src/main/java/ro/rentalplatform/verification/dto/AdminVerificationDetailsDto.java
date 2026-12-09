package ro.rentalplatform.verification.dto;

import ro.rentalplatform.verification.domain.AuditAction;
import ro.rentalplatform.verification.domain.DocumentKind;
import ro.rentalplatform.verification.domain.RejectionReason;
import ro.rentalplatform.verification.domain.VerificationStatus;
import ro.rentalplatform.verification.domain.VerificationType;

import java.time.Instant;
import java.util.List;

/** Detaliile unei cereri de verificare pentru comparație de către administrator (VER-07, VER-09). */
public record AdminVerificationDetailsDto(
        Long id,
        VerificationType type,
        VerificationStatus status,
        AdminVerificationSummaryDto.ApplicantDto applicant,
        Long listingId,
        String listingTitle,
        Instant createdAt,
        ListingInfoDto listing,
        List<DocumentDto> documents,
        List<AuditEntryDto> auditEntries,
        RejectionReason rejectionReason,
        String adminComment,
        Instant consentGivenAt,
        Long decidedBy,
        Instant decidedAt,
        Instant expiresAt,
        String cadastralNumber
) {

    public record ListingInfoDto(
            Long id,
            String title,
            String address,
            String city,
            String propertyType
    ) {
    }

    public record DocumentDto(
            Long id,
            DocumentKind kind,
            String contentType,
            Instant expiresAt
    ) {
    }

    public record AuditEntryDto(
            Long id,
            Long actorId,
            AuditAction action,
            Instant createdAt
    ) {
    }
}
