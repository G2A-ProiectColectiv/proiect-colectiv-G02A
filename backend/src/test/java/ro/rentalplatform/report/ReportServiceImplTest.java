package ro.rentalplatform.report;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ro.rentalplatform.common.exception.ConflictException;
import ro.rentalplatform.common.exception.ForbiddenOperationException;
import ro.rentalplatform.common.exception.NotFoundException;
import ro.rentalplatform.location.exception.TooManyRequestsException;
import ro.rentalplatform.report.domain.Report;
import ro.rentalplatform.report.domain.ReportReason;
import ro.rentalplatform.report.domain.ReportStatus;
import ro.rentalplatform.report.domain.ReportTargetType;
import ro.rentalplatform.report.dto.CreateReportRequest;
import ro.rentalplatform.report.policy.DailyReportLimiter;
import ro.rentalplatform.report.policy.DailyReportLimiterImpl;
import ro.rentalplatform.report.policy.ReportEligibilityPolicy;
import ro.rentalplatform.report.repository.ReportRepository;
import ro.rentalplatform.report.service.ReportServiceImpl;
import ro.rentalplatform.report.target.ReportTarget;
import ro.rentalplatform.report.target.ReportTargetResolver;
import ro.rentalplatform.security.CurrentUserProvider;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportServiceImplTest {

    private static final Instant NOW = Instant.parse("2026-12-09T18:00:00Z");
    private static final Long REPORTER_ID = 10L;
    private static final Long OWNER_ID = 20L;
    private static final Long TARGET_ID = 100L;

    @Mock
    private ReportRepository reportRepository;
    @Mock
    private ReportTargetResolver targetResolver;
    @Mock
    private CurrentUserProvider currentUserProvider;

    private ReportServiceImpl reportService;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);
        DailyReportLimiter limiter = new DailyReportLimiterImpl(reportRepository, clock);
        reportService = new ReportServiceImpl(
                reportRepository,
                List.of(targetResolver),
                new ReportEligibilityPolicy(),
                limiter,
                currentUserProvider,
                clock
        );
        when(currentUserProvider.getCurrentUserId()).thenReturn(Optional.of(REPORTER_ID));
        when(targetResolver.supports(ReportTargetType.LISTING)).thenReturn(true);
    }

    @Test
    void reportingOwnListingThrowsForbidden() {
        when(targetResolver.resolve(TARGET_ID)).thenReturn(Optional.of(
                new ReportTarget(TARGET_ID, REPORTER_ID, "Apartament", "ACTIVE", true, false)
        ));

        CreateReportRequest request = new CreateReportRequest(
                ReportTargetType.LISTING, TARGET_ID, ReportReason.FAKE_OR_MISLEADING, null
        );
        assertThrows(ForbiddenOperationException.class, () -> reportService.create(request));
    }

    @Test
    void reportingDeletedTargetThrowsNotFound() {
        when(targetResolver.resolve(TARGET_ID)).thenReturn(Optional.of(
                new ReportTarget(TARGET_ID, OWNER_ID, "Apartament", "DELETED", false, true)
        ));

        CreateReportRequest request = new CreateReportRequest(
                ReportTargetType.LISTING, TARGET_ID, ReportReason.FAKE_OR_MISLEADING, null
        );
        assertThrows(NotFoundException.class, () -> reportService.create(request));
    }

    @Test
    void secondOpenReportThrowsConflict() {
        when(targetResolver.resolve(TARGET_ID)).thenReturn(Optional.of(
                new ReportTarget(TARGET_ID, OWNER_ID, "Apartament", "ACTIVE", true, false)
        ));
        when(reportRepository.existsByReporterIdAndTargetTypeAndTargetIdAndStatus(
                REPORTER_ID, ReportTargetType.LISTING, TARGET_ID, ReportStatus.NEW
        )).thenReturn(true);

        CreateReportRequest request = new CreateReportRequest(
                ReportTargetType.LISTING, TARGET_ID, ReportReason.DUPLICATE, "Alt comentariu"
        );
        assertThrows(ConflictException.class, () -> reportService.create(request));
    }

    @Test
    void eleventhReportIn24HoursThrowsTooManyRequests() {
        when(targetResolver.resolve(TARGET_ID)).thenReturn(Optional.of(
                new ReportTarget(TARGET_ID, OWNER_ID, "Apartament", "ACTIVE", true, false)
        ));
        when(reportRepository.existsByReporterIdAndTargetTypeAndTargetIdAndStatus(
                REPORTER_ID, ReportTargetType.LISTING, TARGET_ID, ReportStatus.NEW
        )).thenReturn(false);
        when(reportRepository.countByReporterIdAndCreatedAtAfter(eq(REPORTER_ID), any()))
                .thenReturn(10L);

        CreateReportRequest request = new CreateReportRequest(
                ReportTargetType.LISTING, TARGET_ID, ReportReason.OFFENSIVE, null
        );
        assertThrows(TooManyRequestsException.class, () -> reportService.create(request));
    }

    @Test
    void validReportSavesNewReport() {
        when(targetResolver.resolve(TARGET_ID)).thenReturn(Optional.of(
                new ReportTarget(TARGET_ID, OWNER_ID, "Apartament", "ACTIVE", true, false)
        ));
        when(reportRepository.existsByReporterIdAndTargetTypeAndTargetIdAndStatus(
                REPORTER_ID, ReportTargetType.LISTING, TARGET_ID, ReportStatus.NEW
        )).thenReturn(false);
        when(reportRepository.countByReporterIdAndCreatedAtAfter(eq(REPORTER_ID), any()))
                .thenReturn(2L);

        CreateReportRequest request = new CreateReportRequest(
                ReportTargetType.LISTING, TARGET_ID, ReportReason.PHOTOS_NOT_MATCHING, "  Poze vechi  "
        );
        reportService.create(request);

        ArgumentCaptor<Report> captor = ArgumentCaptor.forClass(Report.class);
        verify(reportRepository).saveAndFlush(captor.capture());
        Report saved = captor.getValue();
        assertEquals(REPORTER_ID, saved.getReporterId());
        assertEquals(ReportStatus.NEW, saved.getStatus());
        assertEquals("Poze vechi", saved.getComment());
        assertEquals(NOW, saved.getCreatedAt());
    }
}
