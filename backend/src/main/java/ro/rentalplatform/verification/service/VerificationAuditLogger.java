package ro.rentalplatform.verification.service;

import ro.rentalplatform.verification.domain.AuditAction;

/** Înregistrează acțiunile asupra cererilor și documentelor de verificare (VER-04, VER-16). */
public interface VerificationAuditLogger {

    void log(Long requestId, Long actorId, AuditAction action);
}
