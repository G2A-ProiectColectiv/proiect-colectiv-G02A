package ro.rentalplatform.report.policy;

/** Limită zilnică pentru trimiterea rapoartelor (RAP-06). */
public interface DailyReportLimiter {

    void checkAllowed(Long reporterId);
}
