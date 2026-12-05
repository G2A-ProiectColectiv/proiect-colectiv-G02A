package ro.rentalplatform.alert.job;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ro.rentalplatform.alert.service.AlertDispatchService;
import ro.rentalplatform.savedsearch.domain.AlertFrequency;

/** Rezumatul săptămânal, luni la 8:00 ora României (ALERT-07). */
@Component
public class WeeklyDigestJob {

    private final AlertDispatchService dispatchService;

    public WeeklyDigestJob(AlertDispatchService dispatchService) {
        this.dispatchService = dispatchService;
    }

    @Scheduled(cron = "0 0 8 * * MON", zone = "Europe/Bucharest")
    @SchedulerLock(name = "weeklyDigestJob", lockAtMostFor = "PT30M", lockAtLeastFor = "PT5M")
    public void run() {
        dispatchService.dispatchDigest(AlertFrequency.WEEKLY);
    }
}
