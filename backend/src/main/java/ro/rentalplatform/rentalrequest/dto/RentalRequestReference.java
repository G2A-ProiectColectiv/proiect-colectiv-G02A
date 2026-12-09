package ro.rentalplatform.rentalrequest.dto;

import ro.rentalplatform.rentalrequest.domain.RequestStatus;

/**
 * Vedere minimală a unei cereri pentru alte module (de exemplu chatul, raportările): titlul, chiriașul și starea.
 *
 * @param active  cerere ACTIVE a unui chiriaș activ
 * @param deleted cerere ștearsă
 */
public record RentalRequestReference(
        Long id,
        String title,
        Long tenantId,
        RequestStatus status,
        boolean active,
        boolean deleted
) {
    public RentalRequestReference(Long id, String title, Long tenantId, boolean active, boolean deleted) {
        this(id, title, tenantId, null, active, deleted);
    }
}
