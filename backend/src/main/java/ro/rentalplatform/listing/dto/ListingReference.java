package ro.rentalplatform.listing.dto;

/**
 * Vedere minimală a unui anunț pentru alte module (de exemplu chatul): titlul, proprietarul și starea.
 *
 * @param active  anunț ACTIVE al unui proprietar activ
 * @param deleted anunț șters (pentru alte module se comportă ca inexistent la pornirea unei acțiuni noi)
 */
public record ListingReference(Long id, String title, Long landlordId, boolean active, boolean deleted) {
}
