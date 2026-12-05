package ro.rentalplatform.alert.service;

import ro.rentalplatform.alert.domain.AlertReason;

public interface AlertService {

    /**
     * Înregistrează o potrivire în așteptare. Idempotent: același anunț nu intră a doua oară pentru aceeași
     * căutare (ALERT-05).
     *
     * @return {@code true} dacă potrivirea e nouă
     */
    boolean record(Long savedSearchId, Long listingId, AlertReason reason);
}
