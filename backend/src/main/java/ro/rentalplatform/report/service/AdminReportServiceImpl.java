package ro.rentalplatform.report.service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.rentalplatform.common.dto.PageResponse;
import ro.rentalplatform.common.exception.BadRequestException;
import ro.rentalplatform.common.exception.ConflictException;
import ro.rentalplatform.common.exception.FieldErrorDto;
import ro.rentalplatform.common.exception.NotFoundException;
import ro.rentalplatform.report.domain.Report;
import ro.rentalplatform.report.domain.ReportReason;
import ro.rentalplatform.report.domain.ReportStatus;
import ro.rentalplatform.report.domain.ReportTargetType;
import ro.rentalplatform.report.dto.AdminReportGroupDetailsDto;
import ro.rentalplatform.report.dto.AdminReportGroupDto;
import ro.rentalplatform.report.dto.CloseReportRequest;
import ro.rentalplatform.report.dto.ReportItemDto;
import ro.rentalplatform.report.event.ReportClosedEvent;
import ro.rentalplatform.report.mapper.ReportMapper;
import ro.rentalplatform.report.repository.ReportGroupProjection;
import ro.rentalplatform.report.repository.ReportRepository;
import ro.rentalplatform.report.target.ReportTarget;
import ro.rentalplatform.report.target.ReportTargetResolver;
import ro.rentalplatform.security.CurrentUserProvider;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class AdminReportServiceImpl implements AdminReportService {

    private final ReportRepository reportRepository;
    private final List<ReportTargetResolver> targetResolvers;
    private final ReportMapper reportMapper;
    private final CurrentUserProvider currentUserProvider;
    private final ApplicationEventPublisher eventPublisher;
    private final Clock clock;

    public AdminReportServiceImpl(ReportRepository reportRepository,
                                  List<ReportTargetResolver> targetResolvers,
                                  ReportMapper reportMapper,
                                  CurrentUserProvider currentUserProvider,
                                  ApplicationEventPublisher eventPublisher,
                                  Clock clock) {
        this.reportRepository = reportRepository;
        this.targetResolvers = targetResolvers;
        this.reportMapper = reportMapper;
        this.currentUserProvider = currentUserProvider;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AdminReportGroupDto> searchGroups(
            ReportTargetType targetType,
            ReportStatus status,
            ReportReason reason,
            Pageable pageable
    ) {
        Page<ReportGroupProjection> page = reportRepository.findGroupedReports(
                targetType != null ? targetType.name() : null,
                status != null ? status.name() : null,
                reason != null ? reason.name() : null,
                pageable
        );

        Map<ReportTargetType, Map<Long, ReportTarget>> targetsByType = resolveTargetsBatch(page.getContent());

        List<AdminReportGroupDto> items = page.getContent().stream()
                .map(row -> {
                    ReportTarget target = targetsByType
                            .getOrDefault(row.getTargetType(), Map.of())
                            .get(row.getTargetId());
                    String title = target != null ? target.title() : "Element #" + row.getTargetId();
                    return new AdminReportGroupDto(
                            row.getTargetType(),
                            row.getTargetId(),
                            title,
                            row.getOpenCount(),
                            row.getTopReason(),
                            row.getLastReportAt(),
                            row.getStatus()
                    );
                })
                .toList();

        return new PageResponse<>(
                items,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public AdminReportGroupDetailsDto getGroupDetails(ReportTargetType targetType, Long targetId) {
        List<Report> reports = reportRepository.findByTargetTypeAndTargetIdOrderByCreatedAtDescIdDesc(
                targetType, targetId
        );
        if (reports.isEmpty()) {
            throw new NotFoundException("Nu există rapoarte pentru acest element.");
        }

        ReportTarget target = resolveSingleTarget(targetType, targetId);
        AdminReportGroupDetailsDto.ReportedItemDto itemDto = target != null
                ? new AdminReportGroupDetailsDto.ReportedItemDto(target.id(), target.title(), target.status())
                : new AdminReportGroupDetailsDto.ReportedItemDto(targetId, "Element #" + targetId, "DELETED");

        List<ReportItemDto> itemReports = reports.stream()
                .map(reportMapper::toItemDto)
                .toList();

        return new AdminReportGroupDetailsDto(targetType, targetId, itemDto, itemReports);
    }

    @Override
    @Transactional
    public void closeReports(ReportTargetType targetType, Long targetId, CloseReportRequest request) {
        if (request.status() != ReportStatus.RESOLVED && request.status() != ReportStatus.REJECTED) {
            throw new BadRequestException(
                    "Statusul de închidere trebuie să fie RESOLVED sau REJECTED.",
                    List.of(new FieldErrorDto("status", "Statusul trebuie să fie RESOLVED sau REJECTED."))
            );
        }

        List<Report> allReports = reportRepository.findByTargetTypeAndTargetIdOrderByCreatedAtDescIdDesc(
                targetType, targetId
        );
        if (allReports.isEmpty()) {
            throw new NotFoundException("Nu există rapoarte pentru acest element.");
        }

        List<Report> openReports = allReports.stream()
                .filter(report -> report.getStatus() == ReportStatus.NEW)
                .toList();
        if (openReports.isEmpty()) {
            throw new ConflictException("Nu există rapoarte deschise pentru acest element.");
        }

        Long adminId = currentUserProvider.getCurrentUserId()
                .orElseThrow(() -> new NotFoundException("Administratorul nu a fost găsit."));
        Instant now = clock.instant();
        String note = blankToNull(request.adminNote());

        Set<Long> reportersToNotify = new LinkedHashSet<>();
        for (Report report : openReports) {
            report.setStatus(request.status());
            report.setAdminNote(note);
            report.setResolvedBy(adminId);
            report.setResolvedAt(now);
            if (report.getReporterId() != null) {
                reportersToNotify.add(report.getReporterId());
            }
        }
        reportRepository.saveAll(openReports);

        ReportClosedEvent.Outcome outcome = request.status() == ReportStatus.RESOLVED
                ? ReportClosedEvent.Outcome.ACTION_TAKEN
                : ReportClosedEvent.Outcome.NO_ISSUE;

        for (Long reporterId : reportersToNotify) {
            eventPublisher.publishEvent(new ReportClosedEvent(reporterId, targetType, outcome));
        }
    }

    private Map<ReportTargetType, Map<Long, ReportTarget>> resolveTargetsBatch(List<ReportGroupProjection> rows) {
        Map<ReportTargetType, List<Long>> idsByType = new EnumMap<>(ReportTargetType.class);
        for (ReportGroupProjection row : rows) {
            idsByType.computeIfAbsent(row.getTargetType(), k -> new ArrayList<>()).add(row.getTargetId());
        }

        Map<ReportTargetType, Map<Long, ReportTarget>> resolved = new EnumMap<>(ReportTargetType.class);
        for (Map.Entry<ReportTargetType, List<Long>> entry : idsByType.entrySet()) {
            targetResolvers.stream()
                    .filter(resolver -> resolver.supports(entry.getKey()))
                    .findFirst()
                    .ifPresent(resolver -> resolved.put(entry.getKey(), resolver.resolveBatch(entry.getValue())));
        }
        return resolved;
    }

    private ReportTarget resolveSingleTarget(ReportTargetType type, Long targetId) {
        return targetResolvers.stream()
                .filter(resolver -> resolver.supports(type))
                .findFirst()
                .flatMap(resolver -> resolver.resolve(targetId))
                .orElse(null);
    }

    private static String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
