package ro.rentalplatform.verification.service;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ro.rentalplatform.storage.privatefile.PrivateDocumentStorage;
import ro.rentalplatform.user.service.UserDataCleaner;
import ro.rentalplatform.user.service.UserService;
import ro.rentalplatform.verification.domain.AuditAction;
import ro.rentalplatform.verification.domain.VerificationDocument;
import ro.rentalplatform.verification.domain.VerificationRequest;
import ro.rentalplatform.verification.repository.VerificationDocumentRepository;
import ro.rentalplatform.verification.repository.VerificationRequestRepository;

import java.util.List;

/** La ștergerea contului, șterge documentele criptate și curăță datele de verificare (NF-27). */
@Component
public class VerificationUserDataCleaner implements UserDataCleaner {

    private final VerificationRequestRepository requestRepository;
    private final VerificationDocumentRepository documentRepository;
    private final PrivateDocumentStorage documentStorage;
    private final VerificationAuditLogger auditLogger;
    private final UserService userService;

    public VerificationUserDataCleaner(VerificationRequestRepository requestRepository,
                                       VerificationDocumentRepository documentRepository,
                                       PrivateDocumentStorage documentStorage,
                                       VerificationAuditLogger auditLogger,
                                       UserService userService) {
        this.requestRepository = requestRepository;
        this.documentRepository = documentRepository;
        this.documentStorage = documentStorage;
        this.auditLogger = auditLogger;
        this.userService = userService;
    }

    @Override
    @Transactional
    public void cleanUp(Long userId) {
        userService.clearIdentityVerification(userId);

        List<VerificationRequest> requests = requestRepository.findByUserId(userId);
        if (requests.isEmpty()) {
            return;
        }

        List<Long> requestIds = requests.stream().map(VerificationRequest::getId).toList();
        List<VerificationDocument> documents = documentRepository.findByRequestIdIn(requestIds);
        for (VerificationDocument document : documents) {
            documentStorage.delete(document.getStorageRef());
        }
        if (!documents.isEmpty()) {
            documentRepository.deleteAll(documents);
        }

        for (VerificationRequest request : requests) {
            request.setCadastralNumber(null);
            request.setAdminComment(null);
            auditLogger.log(request.getId(), null, AuditAction.DOCUMENTS_DELETED);
        }
        requestRepository.saveAll(requests);
    }
}
