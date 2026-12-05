package ro.rentalplatform.listing.event;

/**
 * Un anunț a devenit vizibil în căutare: tocmai a fost creat sau a fost reactivat (RENTED/UNAVAILABLE → ACTIVE).
 * Se publică în tranzacția care salvează anunțul, iar ascultătorii îl procesează după commit. Modulul
 * {@code listing} nu știe cine îl ascultă (alertele, eventual alte etape).
 */
public record ListingActivatedEvent(Long listingId, Reason reason) {

    public enum Reason {
        NEW,
        REACTIVATED
    }
}
