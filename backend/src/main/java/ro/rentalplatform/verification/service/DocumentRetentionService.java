package ro.rentalplatform.verification.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.rentalplatform.storage.privatefile.PrivateDocumentStorage;
import ro.rentalplatform.verification.domain.AuditAction;
import ro.rentalplatform.verification.domain.VerificationDocument;
import ro.rentalplatform.verification.repository.VerificationDocumentRepository;

import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Șterge documentele de verificare ajunse la termenul de retenție de 30 de zile (VER-05). */
@Service
public class DocumentRetentionService {

    private static final Logger log = LoggerFactory.getLogger(DocumentRetentionService.class);

    private final VerificationDocumentRepository documentRepository;
    private final PrivateDocumentStorage documentStorage;
    private final VerificationAuditLogger auditLogger;
    private final Clock clock;

    public DocumentRetentionService(VerificationDocumentRepository documentRepository,
                                    PrivateDocumentStorage documentStorage,
                                    VerificationAuditLogger auditLogger,
                                    Clock clock) {
        this.documentRepository = documentRepository;
        this.documentStorage = documentStorage;
        this.auditLogger = auditLogger;
        this.clock = clock;
    }

    @Transactional
    public int purgeExpiredDocuments() {
        Instant now = clock.instant();
        List<VerificationDocument> expired = documentRepository.findByExpiresAtLessThanEqual(now);
        if (expired.isEmpty()) {
            return 0;
        }

        Set<Long> affectedRequestIds = new LinkedHashSet<>();
        for (VerificationDocument document : expired) {
            try {
                documentStorage.delete(document.getStorageRef());
            } catch (RuntimeException ex) {
                log.warn("Nu am putut șterge fișierul {} la curățarea de retenție", document.getStorageRef(), ex);
            }
            affectedRequestIds.add(document.getRequestId());
        }
        documentRepository.deleteAll(expired);

        for (Long requestId : affectedRequestIds) {
            auditLogger.log(requestId, null, AuditAction.DOCUMENTS_DELETED);
        }
        return expired.size();
    }
}
