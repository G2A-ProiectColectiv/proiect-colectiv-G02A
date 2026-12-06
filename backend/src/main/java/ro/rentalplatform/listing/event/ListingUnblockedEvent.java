package ro.rentalplatform.listing.event;

/** Publicat când un administrator deblochează un anunț (PADM-11). */
public record ListingUnblockedEvent(
        Long listingId,
        String listingTitle,
        Long ownerId
) {
}
