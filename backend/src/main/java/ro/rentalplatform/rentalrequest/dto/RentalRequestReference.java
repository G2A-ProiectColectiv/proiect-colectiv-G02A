package ro.rentalplatform.rentalrequest.dto;

/**
 * Vedere minimală a unei cereri pentru alte module (de exemplu chatul): titlul, chiriașul și starea.
 *
 * @param active  cerere ACTIVE a unui chiriaș activ
 * @param deleted cerere ștearsă
 */
public record RentalRequestReference(Long id, String title, Long tenantId, boolean active, boolean deleted) {
}
