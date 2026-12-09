package ro.rentalplatform.verification.job;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ro.rentalplatform.verification.service.DocumentRetentionService;

/** Job zilnic care șterge documentele de verificare expirate (VER-05, NF-20). */
@Component
public class DocumentRetentionJob {

    private final DocumentRetentionService documentRetentionService;

    public DocumentRetentionJob(DocumentRetentionService documentRetentionService) {
        this.documentRetentionService = documentRetentionService;
    }

    @Scheduled(cron = "${app.verification.retention-cron:0 0 3 * * *}")
    @SchedulerLock(
            name = "verificationDocumentRetentionJob",
            lockAtMostFor = "PT15M",
            lockAtLeastFor = "PT1M"
    )
    public void deleteExpiredDocuments() {
        documentRetentionService.purgeExpiredDocuments();
    }
}
