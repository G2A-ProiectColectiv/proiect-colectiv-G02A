package ro.rentalplatform.alert.job;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ro.rentalplatform.alert.service.AlertDispatchService;
import ro.rentalplatform.savedsearch.domain.AlertFrequency;

/** Rezumatul zilnic, la 8:00 ora României (ALERT-07). */
@Component
public class DailyDigestJob {

    private final AlertDispatchService dispatchService;

    public DailyDigestJob(AlertDispatchService dispatchService) {
        this.dispatchService = dispatchService;
    }

    @Scheduled(cron = "0 0 8 * * *", zone = "Europe/Bucharest")
    @SchedulerLock(name = "dailyDigestJob", lockAtMostFor = "PT30M", lockAtLeastFor = "PT5M")
    public void run() {
        dispatchService.dispatchDigest(AlertFrequency.DAILY);
    }
}
