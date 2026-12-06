package ro.rentalplatform.rentalrequest.event;

import ro.rentalplatform.common.domain.BlockReason;

/** Publicat când un administrator blochează o cerere de închiriere (PADM-17). */
public record RequestBlockedEvent(
        Long requestId,
        String requestTitle,
        Long tenantId,
        BlockReason reason,
        String comment
) {
}
