package ro.rentalplatform.listing.dto;

import ro.rentalplatform.listing.domain.ListingStatus;

/**
 * Vedere minimală a unui anunț pentru alte module (de exemplu chatul, raportările): titlul, proprietarul și starea.
 *
 * @param active  anunț ACTIVE al unui proprietar activ
 * @param deleted anunț șters (pentru alte module se comportă ca inexistent la pornirea unei acțiuni noi)
 */
public record ListingReference(
        Long id,
        String title,
        Long landlordId,
        ListingStatus status,
        boolean active,
        boolean deleted
) {
    public ListingReference(Long id, String title, Long landlordId, boolean active, boolean deleted) {
        this(id, title, landlordId, null, active, deleted);
    }
}
