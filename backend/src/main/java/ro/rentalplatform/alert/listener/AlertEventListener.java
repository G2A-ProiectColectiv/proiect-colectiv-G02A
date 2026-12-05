package ro.rentalplatform.alert.listener;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import ro.rentalplatform.alert.domain.AlertReason;
import ro.rentalplatform.alert.matching.SavedSearchMatcher;
import ro.rentalplatform.alert.service.AlertService;
import ro.rentalplatform.listing.event.ListingActivatedEvent;
import ro.rentalplatform.savedsearch.service.AlertableSearch;

import java.util.List;

/**
 * Înregistrează potrivirile după ce anunțul a fost salvat, în fundal. Dacă potrivirea eșuează, anunțul rămâne
 * publicat, iar eroarea rămâne în log (ALERT-11).
 */
@Slf4j
@Component
public class AlertEventListener {

    private final SavedSearchMatcher matcher;
    private final AlertService alertService;

    public AlertEventListener(SavedSearchMatcher matcher, AlertService alertService) {
        this.matcher = matcher;
        this.alertService = alertService;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onListingActivated(ListingActivatedEvent event) {
        try {
            AlertReason reason = AlertReason.from(event.reason());
            List<AlertableSearch> matches = matcher.findMatching(event);
            for (AlertableSearch search : matches) {
                alertService.record(search.id(), event.listingId(), reason);
            }
        } catch (RuntimeException ex) {
            log.error("Potrivirea alertelor pentru anunțul {} a eșuat", event.listingId(), ex);
        }
    }
}
