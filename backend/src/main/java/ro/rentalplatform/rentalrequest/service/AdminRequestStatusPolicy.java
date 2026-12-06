package ro.rentalplatform.rentalrequest.service;

import org.springframework.stereotype.Component;
import ro.rentalplatform.common.domain.StatusTransitionPolicy;
import ro.rentalplatform.rentalrequest.domain.RequestStatus;

/**
 * Tranziții permise exclusiv administratorului (PADM-17):
 * ACTIVE | FOUND | CLOSED -> BLOCKED
 * BLOCKED -> ACTIVE
 * orice status non-DELETED -> DELETED
 */
@Component
public class AdminRequestStatusPolicy implements StatusTransitionPolicy<RequestStatus> {

    @Override
    public boolean isAllowed(RequestStatus from, RequestStatus to) {
        if (from == null || to == null || from == to || from == RequestStatus.DELETED) {
            return false;
        }
        if (to == RequestStatus.DELETED) {
            return true;
        }
        if (to == RequestStatus.BLOCKED) {
            return from == RequestStatus.ACTIVE
                    || from == RequestStatus.FOUND
                    || from == RequestStatus.CLOSED;
        }
        if (to == RequestStatus.ACTIVE) {
            return from == RequestStatus.BLOCKED;
        }
        return false;
    }
}
