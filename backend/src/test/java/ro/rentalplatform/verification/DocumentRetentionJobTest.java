package ro.rentalplatform.verification;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ro.rentalplatform.storage.privatefile.PrivateDocumentStorage;
import ro.rentalplatform.verification.domain.AuditAction;
import ro.rentalplatform.verification.domain.DocumentKind;
import ro.rentalplatform.verification.domain.VerificationDocument;
import ro.rentalplatform.verification.job.DocumentRetentionJob;
import ro.rentalplatform.verification.repository.VerificationDocumentRepository;
import ro.rentalplatform.verification.service.DocumentRetentionService;
import ro.rentalplatform.verification.service.VerificationAuditLogger;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DocumentRetentionJobTest {

    private static final Instant NOW = Instant.parse("2026-12-09T03:00:00Z");

    @Mock
    private VerificationDocumentRepository documentRepository;
    @Mock
    private PrivateDocumentStorage documentStorage;
    @Mock
    private VerificationAuditLogger auditLogger;

    @Test
    void deleteExpiredDocumentsRemovesFilesAndRowsAfter30Days() {
        VerificationDocument doc1 = VerificationDocument.builder()
                .id(1L).requestId(11L).kind(DocumentKind.ID_FRONT)
                .contentType("image/jpeg").storageRef("a.enc").expiresAt(NOW.minusSeconds(60))
                .build();
        VerificationDocument doc2 = VerificationDocument.builder()
                .id(2L).requestId(11L).kind(DocumentKind.ID_BACK)
                .contentType("image/jpeg").storageRef("b.enc").expiresAt(NOW)
                .build();
        when(documentRepository.findByExpiresAtLessThanEqual(NOW)).thenReturn(List.of(doc1, doc2));

        DocumentRetentionService service = new DocumentRetentionService(
                documentRepository, documentStorage, auditLogger, Clock.fixed(NOW, ZoneOffset.UTC)
        );
        DocumentRetentionJob job = new DocumentRetentionJob(service);

        job.deleteExpiredDocuments();

        verify(documentStorage).delete("a.enc");
        verify(documentStorage).delete("b.enc");
        verify(documentRepository).deleteAll(List.of(doc1, doc2));
        verify(auditLogger).log(11L, null, AuditAction.DOCUMENTS_DELETED);
    }
}
