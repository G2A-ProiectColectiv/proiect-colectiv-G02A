package ro.rentalplatform.report;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import ro.rentalplatform.common.domain.BlockReason;
import ro.rentalplatform.listing.event.ListingBlockedEvent;
import ro.rentalplatform.listing.event.ListingsDeletedEvent;
import ro.rentalplatform.rentalrequest.event.RequestBlockedEvent;
import ro.rentalplatform.rentalrequest.event.RequestsDeletedEvent;
import ro.rentalplatform.report.domain.Report;
import ro.rentalplatform.report.domain.ReportReason;
import ro.rentalplatform.report.domain.ReportStatus;
import ro.rentalplatform.report.domain.ReportTargetType;
import ro.rentalplatform.report.event.ReportClosedEvent;
import ro.rentalplatform.report.listener.ReportAutoCloser;
import ro.rentalplatform.report.repository.ReportRepository;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportAutoCloserTest {

    private static final Instant NOW = Instant.parse("2026-12-09T18:00:00Z");

    @Mock
    private ReportRepository reportRepository;
    @Mock
    private ApplicationEventPublisher eventPublisher;

    private ReportAutoCloser autoCloser;

    @BeforeEach
    void setUp() {
        autoCloser = new ReportAutoCloser(reportRepository, eventPublisher, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void blockingListingClosesAllOpenReportsAndNotifiesReporters() {
        Report r1 = openReport(101L, ReportTargetType.LISTING, 5L);
        Report r2 = openReport(102L, ReportTargetType.LISTING, 5L);
        when(reportRepository.findByTargetTypeAndTargetIdAndStatus(
                ReportTargetType.LISTING, 5L, ReportStatus.NEW
        )).thenReturn(List.of(r1, r2));

        autoCloser.onListingBlocked(new ListingBlockedEvent(5L, "Titlu", 9L, BlockReason.FAKE_CONTENT, null));

        assertEquals(ReportStatus.RESOLVED, r1.getStatus());
        assertEquals(ReportStatus.RESOLVED, r2.getStatus());
        assertEquals(NOW, r1.getResolvedAt());
        verify(reportRepository).saveAll(List.of(r1, r2));

        ArgumentCaptor<ReportClosedEvent> captor = ArgumentCaptor.forClass(ReportClosedEvent.class);
        verify(eventPublisher, times(2)).publishEvent(captor.capture());
        assertEquals(ReportClosedEvent.Outcome.ACTION_TAKEN, captor.getAllValues().get(0).outcome());
    }

    @Test
    void deletingListingsAndRequestsClosesOpenReports() {
        Report listingReport = openReport(101L, ReportTargetType.LISTING, 7L);
        Report requestReport = openReport(103L, ReportTargetType.REQUEST, 8L);
        when(reportRepository.findByTargetTypeAndTargetIdAndStatus(
                ReportTargetType.LISTING, 7L, ReportStatus.NEW
        )).thenReturn(List.of(listingReport));
        when(reportRepository.findByTargetTypeAndTargetIdAndStatus(
                ReportTargetType.REQUEST, 8L, ReportStatus.NEW
        )).thenReturn(List.of(requestReport));

        autoCloser.onListingsDeleted(new ListingsDeletedEvent(List.of(7L)));
        autoCloser.onRequestsDeleted(new RequestsDeletedEvent(List.of(8L)));

        assertEquals(ReportStatus.RESOLVED, listingReport.getStatus());
        assertEquals(ReportStatus.RESOLVED, requestReport.getStatus());
    }

    @Test
    void blockingRequestClosesOpenReports() {
        Report requestReport = openReport(null, ReportTargetType.REQUEST, 12L);
        when(reportRepository.findByTargetTypeAndTargetIdAndStatus(
                ReportTargetType.REQUEST, 12L, ReportStatus.NEW
        )).thenReturn(List.of(requestReport));

        autoCloser.onRequestBlocked(new RequestBlockedEvent(12L, "Cerere", 3L, BlockReason.OFFENSIVE, null));

        assertEquals(ReportStatus.RESOLVED, requestReport.getStatus());
        verify(reportRepository).saveAll(List.of(requestReport));
    }

    private static Report openReport(Long reporterId, ReportTargetType type, Long targetId) {
        return Report.builder()
                .reporterId(reporterId)
                .targetType(type)
                .targetId(targetId)
                .reason(ReportReason.FAKE_OR_MISLEADING)
                .status(ReportStatus.NEW)
                .createdAt(NOW)
                .build();
    }
}
