package ro.rentalplatform.listing.service;

import ro.rentalplatform.listing.dto.ListingZoneInfo;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** Operații pe metadatele de zonă ale anunțurilor, folosite de modulul {@code zone}. */
public interface ListingZoneService {

    Optional<ListingZoneInfo> findZoneInfo(Long listingId);

    void markZoneComputed(Long listingId, Instant computedAt);

    void markZoneAttemptFailed(Long listingId, Instant attemptedAt);

    void clearZoneComputed(Long listingId);

    List<Long> findActiveIdsNeedingZoneRefresh(Instant staleBefore);
}
