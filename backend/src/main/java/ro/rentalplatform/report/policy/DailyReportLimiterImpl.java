package ro.rentalplatform.report.policy;

import org.springframework.stereotype.Component;
import ro.rentalplatform.location.exception.TooManyRequestsException;
import ro.rentalplatform.report.repository.ReportRepository;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

/** Limitează utilizatorul la maximum 10 rapoarte în ultimele 24 de ore (RAP-06). */
@Component
public class DailyReportLimiterImpl implements DailyReportLimiter {

    public static final int MAX_REPORTS_PER_24H = 10;

    private final ReportRepository reportRepository;
    private final Clock clock;

    public DailyReportLimiterImpl(ReportRepository reportRepository, Clock clock) {
        this.reportRepository = reportRepository;
        this.clock = clock;
    }

    @Override
    public void checkAllowed(Long reporterId) {
        Instant since = clock.instant().minus(Duration.ofHours(24));
        long count = reportRepository.countByReporterIdAndCreatedAtAfter(reporterId, since);
        if (count >= MAX_REPORTS_PER_24H) {
            throw new TooManyRequestsException(
                    "Ai atins limita de " + MAX_REPORTS_PER_24H + " rapoarte în ultimele 24 de ore."
            );
        }
    }
}
