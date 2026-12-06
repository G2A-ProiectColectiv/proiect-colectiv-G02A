package ro.rentalplatform.rentalrequest.event;

/** Publicat când un administrator deblochează o cerere de închiriere (PADM-17). */
public record RequestUnblockedEvent(
        Long requestId,
        String requestTitle,
        Long tenantId
) {
}
