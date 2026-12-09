package ro.rentalplatform.verification.job;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ro.rentalplatform.verification.service.VerificationExpiryService;

/** Job zilnic pentru notificarea expirării apropiate și expirarea verificărilor (VER-14, NF-20). */
@Component
public class VerificationExpiryJob {

    private final VerificationExpiryService expiryService;

    public VerificationExpiryJob(VerificationExpiryService expiryService) {
        this.expiryService = expiryService;
    }

    @Scheduled(cron = "${app.verification.expiry-cron:0 30 3 * * *}")
    @SchedulerLock(
            name = "verificationExpiryJob",
            lockAtMostFor = "PT15M",
            lockAtLeastFor = "PT1M"
    )
    public void checkExpiries() {
        expiryService.processExpiries();
    }
}
