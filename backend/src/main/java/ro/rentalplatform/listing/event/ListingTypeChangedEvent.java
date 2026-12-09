package ro.rentalplatform.listing.event;

import ro.rentalplatform.listing.domain.PropertyType;

/** Emis la schimbarea tipului proprietății unui anunț, pentru reevaluarea verificării proprietății (VER-13). */
public record ListingTypeChangedEvent(
        Long listingId,
        PropertyType oldType,
        PropertyType newType
) {
}
