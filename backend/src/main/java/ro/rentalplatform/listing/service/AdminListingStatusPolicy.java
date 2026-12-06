package ro.rentalplatform.listing.service;

import org.springframework.stereotype.Component;
import ro.rentalplatform.common.domain.StatusTransitionPolicy;
import ro.rentalplatform.listing.domain.ListingStatus;

/**
 * Tranziții permise exclusiv administratorului (PADM-14):
 * ACTIVE | RENTED | UNAVAILABLE -> BLOCKED
 * BLOCKED -> ACTIVE
 * orice status non-DELETED -> DELETED
 */
@Component
public class AdminListingStatusPolicy implements StatusTransitionPolicy<ListingStatus> {

    @Override
    public boolean isAllowed(ListingStatus from, ListingStatus to) {
        if (from == null || to == null || from == to || from == ListingStatus.DELETED) {
            return false;
        }
        if (to == ListingStatus.DELETED) {
            return true;
        }
        if (to == ListingStatus.BLOCKED) {
            return from == ListingStatus.ACTIVE
                    || from == ListingStatus.RENTED
                    || from == ListingStatus.UNAVAILABLE;
        }
        if (to == ListingStatus.ACTIVE) {
            return from == ListingStatus.BLOCKED;
        }
        return false;
    }
}
