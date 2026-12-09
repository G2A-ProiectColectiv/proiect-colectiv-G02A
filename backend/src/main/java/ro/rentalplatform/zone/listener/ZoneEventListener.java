package ro.rentalplatform.zone.listener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import ro.rentalplatform.listing.event.ListingActivatedEvent;
import ro.rentalplatform.listing.event.ListingCoordinatesChangedEvent;
import ro.rentalplatform.zone.service.ZoneComputationService;

/**
 * Declanșează în fundal calculul facilităților după activarea unui anunț sau schimbarea coordonatelor (GEOD-05, ZONA-05).
 */
@Component
@ConditionalOnProperty(name = "app.geo.async-listener.enabled", havingValue = "true", matchIfMissing = true)
public class ZoneEventListener {

    private static final Logger log = LoggerFactory.getLogger(ZoneEventListener.class);

    private final ZoneComputationService zoneComputationService;

    public ZoneEventListener(ZoneComputationService zoneComputationService) {
        this.zoneComputationService = zoneComputationService;
    }

    @Async("geoExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onListingActivated(ListingActivatedEvent event) {
        computeSafely(event.listingId());
    }

    @Async("geoExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onListingCoordinatesChanged(ListingCoordinatesChangedEvent event) {
        computeSafely(event.listingId());
    }

    private void computeSafely(Long listingId) {
        try {
            zoneComputationService.compute(listingId);
        } catch (RuntimeException ex) {
            log.error("Calculul zonei pentru anunțul {} a eșuat neașteptat", listingId, ex);
        }
    }
}
