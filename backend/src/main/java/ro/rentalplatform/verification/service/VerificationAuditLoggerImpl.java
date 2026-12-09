package ro.rentalplatform.verification.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.rentalplatform.verification.domain.AuditAction;
import ro.rentalplatform.verification.domain.VerificationAuditEntry;
import ro.rentalplatform.verification.repository.VerificationAuditRepository;

import java.time.Clock;

@Service
public class VerificationAuditLoggerImpl implements VerificationAuditLogger {

    private final VerificationAuditRepository auditRepository;
    private final Clock clock;

    public VerificationAuditLoggerImpl(VerificationAuditRepository auditRepository, Clock clock) {
        this.auditRepository = auditRepository;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void log(Long requestId, Long actorId, AuditAction action) {
        auditRepository.save(VerificationAuditEntry.builder()
                .requestId(requestId)
                .actorId(actorId)
                .action(action)
                .createdAt(clock.instant())
                .build());
    }
}
