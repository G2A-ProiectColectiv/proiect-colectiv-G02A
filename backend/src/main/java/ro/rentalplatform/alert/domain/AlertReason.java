package ro.rentalplatform.alert.domain;

import ro.rentalplatform.listing.event.ListingActivatedEvent;

public enum AlertReason {
    /** Anunț nou (ALERT-02). */
    NEW,
    /** Anunț reactivat, adică din nou disponibil (ALERT-03). */
    REACTIVATED;

    public static AlertReason from(ListingActivatedEvent.Reason reason) {
        return valueOf(reason.name());
    }
}
