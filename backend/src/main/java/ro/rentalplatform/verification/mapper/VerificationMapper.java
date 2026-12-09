package ro.rentalplatform.verification.mapper;

import org.springframework.stereotype.Component;
import ro.rentalplatform.verification.domain.VerificationAuditEntry;
import ro.rentalplatform.verification.domain.VerificationDocument;
import ro.rentalplatform.verification.domain.VerificationRequest;
import ro.rentalplatform.verification.domain.VerificationStatus;
import ro.rentalplatform.verification.domain.VerificationType;
import ro.rentalplatform.verification.dto.AdminVerificationDetailsDto;
import ro.rentalplatform.verification.dto.VerificationStatusDto;

@Component
public class VerificationMapper {

    public VerificationStatusDto toStatusDto(VerificationRequest request, String nextStep) {
        return new VerificationStatusDto(
                request.getId(),
                request.getType(),
                request.getStatus(),
                request.getListingId(),
                request.getRejectionReason(),
                request.getAdminComment(),
                request.getCreatedAt(),
                request.getDecidedAt(),
                request.getExpiresAt(),
                nextStep
        );
    }

    public VerificationStatusDto notSubmitted(VerificationType type, Long listingId, String nextStep) {
        return new VerificationStatusDto(
                null,
                type,
                VerificationStatus.NOT_SUBMITTED,
                listingId,
                null,
                null,
                null,
                null,
                null,
                nextStep
        );
    }

    public AdminVerificationDetailsDto.DocumentDto toDocumentDto(VerificationDocument document) {
        return new AdminVerificationDetailsDto.DocumentDto(
                document.getId(),
                document.getKind(),
                document.getContentType(),
                document.getExpiresAt()
        );
    }

    public AdminVerificationDetailsDto.AuditEntryDto toAuditEntryDto(VerificationAuditEntry entry) {
        return new AdminVerificationDetailsDto.AuditEntryDto(
                entry.getId(),
                entry.getActorId(),
                entry.getAction(),
                entry.getCreatedAt()
        );
    }
}
