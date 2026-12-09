package ro.rentalplatform.verification.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ro.rentalplatform.verification.domain.VerificationRequest;
import ro.rentalplatform.verification.domain.VerificationStatus;
import ro.rentalplatform.verification.domain.VerificationType;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface VerificationRequestRepository extends JpaRepository<VerificationRequest, Long> {

    Optional<VerificationRequest> findTopByUserIdAndTypeOrderByCreatedAtDescIdDesc(
            Long userId,
            VerificationType type
    );

    List<VerificationRequest> findByUserIdAndTypeOrderByCreatedAtDescIdDesc(
            Long userId,
            VerificationType type
    );

    List<VerificationRequest> findByListingIdInOrderByCreatedAtDescIdDesc(Collection<Long> listingIds);

    List<VerificationRequest> findByUserId(Long userId);

    boolean existsByUserIdAndTypeAndStatusIn(
            Long userId,
            VerificationType type,
            Collection<VerificationStatus> statuses
    );

    boolean existsByListingIdAndTypeAndStatusIn(
            Long listingId,
            VerificationType type,
            Collection<VerificationStatus> statuses
    );

    long countByUserIdAndTypeAndCreatedAtAfter(Long userId, VerificationType type, Instant since);

    long countByListingIdAndTypeAndCreatedAtAfter(Long listingId, VerificationType type, Instant since);

    List<VerificationRequest> findByUserIdAndTypeAndStatus(
            Long userId,
            VerificationType type,
            VerificationStatus status
    );

    List<VerificationRequest> findByListingIdAndTypeAndStatus(
            Long listingId,
            VerificationType type,
            VerificationStatus status
    );

    List<VerificationRequest> findByStatusAndExpiresAtBefore(VerificationStatus status, Instant cutoff);

    List<VerificationRequest> findByStatusAndExpiryWarningSentAtIsNullAndExpiresAtBetween(
            VerificationStatus status,
            Instant from,
            Instant to
    );

    @Query("""
            SELECT v FROM VerificationRequest v
            WHERE (:type IS NULL OR v.type = :type)
              AND (:status IS NULL OR v.status = :status)
            ORDER BY
              CASE WHEN v.status = ro.rentalplatform.verification.domain.VerificationStatus.PENDING THEN 0 ELSE 1 END ASC,
              CASE WHEN v.status = ro.rentalplatform.verification.domain.VerificationStatus.PENDING
                   THEN v.createdAt END ASC,
              v.createdAt DESC,
              v.id DESC
            """)
    Page<VerificationRequest> findAllForAdmin(
            @Param("type") VerificationType type,
            @Param("status") VerificationStatus status,
            Pageable pageable
    );
}
