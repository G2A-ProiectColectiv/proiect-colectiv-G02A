package ro.rentalplatform.verification.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.rentalplatform.common.exception.NotFoundException;
import ro.rentalplatform.security.CurrentUserProvider;
import ro.rentalplatform.storage.privatefile.PrivateDocumentStorage;
import ro.rentalplatform.verification.domain.AuditAction;
import ro.rentalplatform.verification.domain.VerificationDocument;
import ro.rentalplatform.verification.repository.VerificationDocumentRepository;

/** Încarcă documentele criptate pentru administrator și înregistrează fiecare accesare (VER-04). */
@Service
public class VerificationDocumentAccessService {

    private final VerificationDocumentRepository documentRepository;
    private final PrivateDocumentStorage documentStorage;
    private final VerificationAuditLogger auditLogger;
    private final CurrentUserProvider currentUserProvider;

    public VerificationDocumentAccessService(VerificationDocumentRepository documentRepository,
                                             PrivateDocumentStorage documentStorage,
                                             VerificationAuditLogger auditLogger,
                                             CurrentUserProvider currentUserProvider) {
        this.documentRepository = documentRepository;
        this.documentStorage = documentStorage;
        this.auditLogger = auditLogger;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional
    public DocumentPayload loadForAdmin(Long verificationId, Long documentId) {
        VerificationDocument document = documentRepository.findByIdAndRequestId(documentId, verificationId)
                .orElseThrow(() -> new NotFoundException("Documentul nu mai este disponibil."));

        byte[] content = documentStorage.load(document.getStorageRef());
        Long adminId = currentUserProvider.getCurrentUserId().orElse(null);
        auditLogger.log(verificationId, adminId, AuditAction.DOCUMENT_VIEWED);

        return new DocumentPayload(content, document.getContentType());
    }

    public record DocumentPayload(byte[] content, String contentType) {
    }
}
