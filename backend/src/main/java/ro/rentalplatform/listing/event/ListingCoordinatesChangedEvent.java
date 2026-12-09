package ro.rentalplatform.listing.event;

/** Eveniment emis după modificarea coordonatelor unui anunț (VER-13, ZONA-05). */
public record ListingCoordinatesChangedEvent(
        Long listingId,
        double oldLatitude,
        double oldLongitude,
        double newLatitude,
        double newLongitude
) {
}
