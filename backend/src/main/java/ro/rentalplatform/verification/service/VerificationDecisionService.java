package ro.rentalplatform.verification.service;

import org.springframework.data.domain.Pageable;
import ro.rentalplatform.common.dto.PageResponse;
import ro.rentalplatform.verification.domain.VerificationStatus;
import ro.rentalplatform.verification.domain.VerificationType;
import ro.rentalplatform.verification.dto.AdminVerificationDetailsDto;
import ro.rentalplatform.verification.dto.AdminVerificationSummaryDto;
import ro.rentalplatform.verification.dto.ApproveVerificationRequest;
import ro.rentalplatform.verification.dto.RejectVerificationRequest;
import ro.rentalplatform.verification.dto.RevokeVerificationRequest;

public interface VerificationDecisionService {

    PageResponse<AdminVerificationSummaryDto> search(
            VerificationType type,
            VerificationStatus status,
            Pageable pageable
    );

    AdminVerificationDetailsDto getDetails(Long id);

    void approve(Long id, ApproveVerificationRequest request);

    void reject(Long id, RejectVerificationRequest request);

    void revoke(Long id, RevokeVerificationRequest request);
}
