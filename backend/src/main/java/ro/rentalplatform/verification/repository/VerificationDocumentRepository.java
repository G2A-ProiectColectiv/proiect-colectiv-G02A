package ro.rentalplatform.verification.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.rentalplatform.verification.domain.VerificationDocument;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface VerificationDocumentRepository extends JpaRepository<VerificationDocument, Long> {

    List<VerificationDocument> findByRequestIdOrderByIdAsc(Long requestId);

    List<VerificationDocument> findByRequestIdIn(Collection<Long> requestIds);

    Optional<VerificationDocument> findByIdAndRequestId(Long id, Long requestId);

    List<VerificationDocument> findByExpiresAtLessThanEqual(Instant cutoff);
}
