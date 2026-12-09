package ro.rentalplatform.report.listener;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import ro.rentalplatform.listing.event.ListingBlockedEvent;
import ro.rentalplatform.listing.event.ListingsDeletedEvent;
import ro.rentalplatform.rentalrequest.event.RequestBlockedEvent;
import ro.rentalplatform.rentalrequest.event.RequestsDeletedEvent;
import ro.rentalplatform.report.domain.Report;
import ro.rentalplatform.report.domain.ReportStatus;
import ro.rentalplatform.report.domain.ReportTargetType;
import ro.rentalplatform.report.event.ReportClosedEvent;
import ro.rentalplatform.report.repository.ReportRepository;

import java.time.Clock;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Închide rapoartele deschise când adminul blochează sau șterge elementul raportat (RAP-09, RAP-13).
 * Nu ia nicio măsură automată după numărul de rapoarte (RAP-10).
 */
@Component
public class ReportAutoCloser {

    private final ReportRepository reportRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final Clock clock;

    public ReportAutoCloser(ReportRepository reportRepository,
                            ApplicationEventPublisher eventPublisher,
                            Clock clock) {
        this.reportRepository = reportRepository;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @EventListener
    public void onListingBlocked(ListingBlockedEvent event) {
        resolveOpenReports(ReportTargetType.LISTING, event.listingId());
    }

    @EventListener
    public void onListingsDeleted(ListingsDeletedEvent event) {
        if (event.listingIds() == null) {
            return;
        }
        for (Long listingId : event.listingIds()) {
            resolveOpenReports(ReportTargetType.LISTING, listingId);
        }
    }

    @EventListener
    public void onRequestBlocked(RequestBlockedEvent event) {
        resolveOpenReports(ReportTargetType.REQUEST, event.requestId());
    }

    @EventListener
    public void onRequestsDeleted(RequestsDeletedEvent event) {
        if (event.requestIds() == null) {
            return;
        }
        for (Long requestId : event.requestIds()) {
            resolveOpenReports(ReportTargetType.REQUEST, requestId);
        }
    }

    private void resolveOpenReports(ReportTargetType targetType, Long targetId) {
        if (targetId == null) {
            return;
        }
        List<Report> openReports = reportRepository.findByTargetTypeAndTargetIdAndStatus(
                targetType, targetId, ReportStatus.NEW
        );
        if (openReports.isEmpty()) {
            return;
        }

        Instant now = clock.instant();
        Set<Long> reportersToNotify = new LinkedHashSet<>();
        for (Report report : openReports) {
            report.setStatus(ReportStatus.RESOLVED);
            report.setResolvedAt(now);
            if (report.getReporterId() != null) {
                reportersToNotify.add(report.getReporterId());
            }
        }
        reportRepository.saveAll(openReports);

        for (Long reporterId : reportersToNotify) {
            eventPublisher.publishEvent(new ReportClosedEvent(
                    reporterId,
                    targetType,
                    ReportClosedEvent.Outcome.ACTION_TAKEN
            ));
        }
    }
}
