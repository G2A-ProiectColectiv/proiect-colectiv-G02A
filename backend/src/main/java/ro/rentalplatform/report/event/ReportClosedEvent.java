package ro.rentalplatform.report.event;

import ro.rentalplatform.report.domain.ReportTargetType;

/** Publicat la închiderea unui raport (manual sau automat la blocare/ștergere), pentru notificarea raportorului (RAP-12). */
public record ReportClosedEvent(
        Long reporterId,
        ReportTargetType targetType,
        Outcome outcome
) {

    public enum Outcome {
        ACTION_TAKEN,
        NO_ISSUE
    }
}
