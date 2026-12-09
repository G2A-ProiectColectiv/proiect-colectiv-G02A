package ro.rentalplatform.report;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import ro.rentalplatform.common.dto.PageResponse;
import ro.rentalplatform.common.exception.BadRequestException;
import ro.rentalplatform.report.domain.Report;
import ro.rentalplatform.report.domain.ReportReason;
import ro.rentalplatform.report.domain.ReportStatus;
import ro.rentalplatform.report.domain.ReportTargetType;
import ro.rentalplatform.report.dto.AdminReportGroupDetailsDto;
import ro.rentalplatform.report.dto.AdminReportGroupDto;
import ro.rentalplatform.report.dto.CloseReportRequest;
import ro.rentalplatform.report.event.ReportClosedEvent;
import ro.rentalplatform.report.mapper.ReportMapper;
import ro.rentalplatform.report.repository.ReportGroupProjection;
import ro.rentalplatform.report.repository.ReportRepository;
import ro.rentalplatform.report.service.AdminReportServiceImpl;
import ro.rentalplatform.report.target.ReportTarget;
import ro.rentalplatform.report.target.ReportTargetResolver;
import ro.rentalplatform.security.CurrentUserProvider;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminReportServiceImplTest {

    private static final Instant NOW = Instant.parse("2026-12-09T18:00:00Z");
    private static final Long ADMIN_ID = 1L;
    private static final Long TARGET_ID = 55L;

    @Mock
    private ReportRepository reportRepository;
    @Mock
    private ReportTargetResolver listingResolver;
    @Mock
    private CurrentUserProvider currentUserProvider;
    @Mock
    private ApplicationEventPublisher eventPublisher;

    private AdminReportServiceImpl adminReportService;

    @BeforeEach
    void setUp() {
        adminReportService = new AdminReportServiceImpl(
                reportRepository,
                List.of(listingResolver),
                new ReportMapper(),
                currentUserProvider,
                eventPublisher,
                Clock.fixed(NOW, ZoneOffset.UTC)
        );
    }

    @Test
    void searchGroupsResolvesTitlesInBatch() {
        ReportGroupProjection projection = new ReportGroupProjection() {
            @Override
            public ReportTargetType getTargetType() {
                return ReportTargetType.LISTING;
            }

            @Override
            public Long getTargetId() {
                return TARGET_ID;
            }

            @Override
            public long getOpenCount() {
                return 3L;
            }

            @Override
            public ReportReason getTopReason() {
                return ReportReason.SUSPECTED_FRAUD;
            }

            @Override
            public Instant getLastReportAt() {
                return NOW;
            }

            @Override
            public ReportStatus getStatus() {
                return ReportStatus.NEW;
            }
        };
        PageRequest pageable = PageRequest.of(0, 20);
        when(reportRepository.findGroupedReports(null, null, null, pageable))
                .thenReturn(new PageImpl<>(List.of(projection), pageable, 1));
        when(listingResolver.supports(ReportTargetType.LISTING)).thenReturn(true);
        when(listingResolver.resolveBatch(List.of(TARGET_ID))).thenReturn(Map.of(
                TARGET_ID,
                new ReportTarget(TARGET_ID, 20L, "Garsonieră Centru", "ACTIVE", true, false)
        ));

        PageResponse<AdminReportGroupDto> result = adminReportService.searchGroups(null, null, null, pageable);

        assertEquals(1, result.items().size());
        assertEquals("Garsonieră Centru", result.items().get(0).title());
        assertEquals(3L, result.items().get(0).openCount());
    }

    @Test
    void getGroupDetailsOmitsReporterIdentityAndIncludesTarget() {
        Report r1 = Report.builder()
                .id(1L)
                .reporterId(99L)
                .targetType(ReportTargetType.LISTING)
                .targetId(TARGET_ID)
                .reason(ReportReason.FAKE_OR_MISLEADING)
                .comment("Preț fals")
                .status(ReportStatus.NEW)
                .createdAt(NOW)
                .build();
        when(reportRepository.findByTargetTypeAndTargetIdOrderByCreatedAtDescIdDesc(
                ReportTargetType.LISTING, TARGET_ID
        )).thenReturn(List.of(r1));
        when(listingResolver.supports(ReportTargetType.LISTING)).thenReturn(true);
        when(listingResolver.resolve(TARGET_ID)).thenReturn(Optional.of(
                new ReportTarget(TARGET_ID, 20L, "Apartament", "ACTIVE", true, false)
        ));

        AdminReportGroupDetailsDto details = adminReportService.getGroupDetails(ReportTargetType.LISTING, TARGET_ID);

        assertEquals("Apartament", details.target().title());
        assertEquals(1, details.reports().size());
        assertEquals("Preț fals", details.reports().get(0).comment());
    }

    @Test
    void closeReportsAsRejectedUpdatesNoteAndPublishesNoIssueEvent() {
        Report r1 = Report.builder()
                .id(1L)
                .reporterId(15L)
                .targetType(ReportTargetType.LISTING)
                .targetId(TARGET_ID)
                .reason(ReportReason.OTHER)
                .status(ReportStatus.NEW)
                .createdAt(NOW)
                .build();
        when(reportRepository.findByTargetTypeAndTargetIdOrderByCreatedAtDescIdDesc(
                ReportTargetType.LISTING, TARGET_ID
        )).thenReturn(List.of(r1));
        when(currentUserProvider.getCurrentUserId()).thenReturn(Optional.of(ADMIN_ID));

        adminReportService.closeReports(
                ReportTargetType.LISTING,
                TARGET_ID,
                new CloseReportRequest(ReportStatus.REJECTED, "  Fără probleme  ")
        );

        assertEquals(ReportStatus.REJECTED, r1.getStatus());
        assertEquals("Fără probleme", r1.getAdminNote());
        assertEquals(ADMIN_ID, r1.getResolvedBy());
        assertEquals(NOW, r1.getResolvedAt());

        ArgumentCaptor<ReportClosedEvent> eventCaptor = ArgumentCaptor.forClass(ReportClosedEvent.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());
        assertEquals(15L, eventCaptor.getValue().reporterId());
        assertEquals(ReportClosedEvent.Outcome.NO_ISSUE, eventCaptor.getValue().outcome());
    }

    @Test
    void closingWithStatusNewThrowsBadRequest() {
        assertThrows(BadRequestException.class, () -> adminReportService.closeReports(
                ReportTargetType.LISTING,
                TARGET_ID,
                new CloseReportRequest(ReportStatus.NEW, null)
        ));
    }
}
