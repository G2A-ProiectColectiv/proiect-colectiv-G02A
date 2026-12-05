package ro.rentalplatform.alert.job;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ro.rentalplatform.alert.service.AlertDispatchService;

/** La fiecare minut trimite alertele „imediat” care au depășit fereastra de grupare (ALERT-06). */
@Component
public class InstantAlertJob {

    private final AlertDispatchService dispatchService;

    public InstantAlertJob(AlertDispatchService dispatchService) {
        this.dispatchService = dispatchService;
    }

    @Scheduled(fixedDelayString = "${app.alerts.instant-check-delay:PT1M}")
    @SchedulerLock(name = "instantAlertJob", lockAtMostFor = "PT10M", lockAtLeastFor = "PT30S")
    public void run() {
        dispatchService.dispatchDueInstant();
    }
}
