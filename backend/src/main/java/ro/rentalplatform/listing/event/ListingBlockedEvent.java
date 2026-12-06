package ro.rentalplatform.listing.event;

import ro.rentalplatform.common.domain.BlockReason;

/** Publicat când un administrator blochează un anunț (PADM-08, PADM-10). */
public record ListingBlockedEvent(
        Long listingId,
        String listingTitle,
        Long ownerId,
        BlockReason reason,
        String comment
) {
}
