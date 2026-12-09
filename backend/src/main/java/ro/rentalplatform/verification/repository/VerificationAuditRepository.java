package ro.rentalplatform.verification.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.rentalplatform.verification.domain.VerificationAuditEntry;

import java.util.List;

public interface VerificationAuditRepository extends JpaRepository<VerificationAuditEntry, Long> {

    List<VerificationAuditEntry> findByRequestIdOrderByCreatedAtAscIdAsc(Long requestId);
}
