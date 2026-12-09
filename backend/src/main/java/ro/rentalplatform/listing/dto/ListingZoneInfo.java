package ro.rentalplatform.listing.dto;

import java.time.Instant;

/** Date geografice și de stare ale unui anunț, expuse către modulul {@code zone}. */
public record ListingZoneInfo(
        Long id,
        double latitude,
        double longitude,
        boolean active,
        Instant zoneComputedAt,
        Instant zoneLastAttemptAt
) {
}
