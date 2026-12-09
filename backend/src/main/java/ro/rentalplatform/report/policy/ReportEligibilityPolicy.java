package ro.rentalplatform.report.policy;

import org.springframework.stereotype.Component;
import ro.rentalplatform.common.exception.ForbiddenOperationException;
import ro.rentalplatform.common.exception.NotFoundException;
import ro.rentalplatform.report.target.ReportTarget;

/** Verifică dacă elementul poate fi raportat de utilizatorul curent (RAP-03). */
@Component
public class ReportEligibilityPolicy {

    public void validate(ReportTarget target, Long reporterId) {
        if (target == null || target.deleted()) {
            throw new NotFoundException("Elementul raportat nu a fost găsit.");
        }
        if (reporterId != null && reporterId.equals(target.ownerId())) {
            throw new ForbiddenOperationException("Nu îți poți raporta propriul element.");
        }
    }
}
