package ro.rentalplatform.zone.job;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ro.rentalplatform.geo.config.GeoProperties;
import ro.rentalplatform.listing.dto.ListingZoneInfo;
import ro.rentalplatform.listing.service.ListingZoneService;
import ro.rentalplatform.zone.service.ZoneComputationService;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Reia calculul pentru anunțurile fără date de zonă (eșec temporar) și reîmprospătează
 * datele mai vechi de 30 de zile (GEOD-05, ZONA-05, NF-20).
 */
@Component
public class ZoneRefreshJob {

    private static final Logger log = LoggerFactory.getLogger(ZoneRefreshJob.class);

    private final ListingZoneService listingZoneService;
    private final ZoneComputationService zoneComputationService;
    private final GeoProperties geoProperties;
    private final Clock clock;

    public ZoneRefreshJob(
            ListingZoneService listingZoneService,
            ZoneComputationService zoneComputationService,
            GeoProperties geoProperties,
            Clock clock
    ) {
        this.listingZoneService = listingZoneService;
        this.zoneComputationService = zoneComputationService;
        this.geoProperties = geoProperties;
        this.clock = clock;
    }

    @Scheduled(
            fixedDelayString = "${app.geo.refresh.check-delay:PT15M}",
            initialDelayString = "${app.geo.refresh.initial-delay:PT10S}"
    )
    @SchedulerLock(
            name = "zoneRefreshJob",
            lockAtMostFor = "${app.geo.refresh.lock-at-most-for:PT10M}",
            lockAtLeastFor = "${app.geo.refresh.lock-at-least-for:PT1M}"
    )
    public void refreshStaleAndMissing() {
        Instant now = clock.instant();
        Instant staleBefore = now.minus(Duration.ofDays(geoProperties.getRefresh().getStaleDays()));
        Instant cooldownCutoff = now.minus(geoProperties.getRefresh().getRetryCooldown());
        int batchLimit = Math.max(1, geoProperties.getRefresh().getBatchSize());

        List<Long> candidateIds = listingZoneService.findActiveIdsNeedingZoneRefresh(staleBefore);
        int processed = 0;

        for (Long listingId : candidateIds) {
            if (processed >= batchLimit) {
                break;
            }
            Optional<ListingZoneInfo> infoOpt = listingZoneService.findZoneInfo(listingId);
            if (infoOpt.isEmpty() || !infoOpt.get().active()) {
                continue;
            }
            Instant lastAttempt = infoOpt.get().zoneLastAttemptAt();
            if (lastAttempt != null && lastAttempt.isAfter(cooldownCutoff)) {
                continue;
            }
            try {
                zoneComputationService.compute(listingId);
            } catch (RuntimeException ex) {
                log.error("Reîmprospătarea zonei pentru anunțul {} a eșuat", listingId, ex);
            }
            processed++;
        }
    }
}
