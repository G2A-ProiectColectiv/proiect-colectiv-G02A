package ro.rentalplatform.admin.service;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.rentalplatform.admin.dto.AdminRequestDetailsDto;
import ro.rentalplatform.admin.dto.AdminRequestSearchCriteria;
import ro.rentalplatform.admin.dto.AdminRequestSummaryDto;
import ro.rentalplatform.admin.dto.BlockContentRequest;
import ro.rentalplatform.admin.dto.DeleteContentRequest;
import ro.rentalplatform.common.dto.PageResponse;
import ro.rentalplatform.common.exception.NotFoundException;
import ro.rentalplatform.rentalrequest.dto.ModerationRequestDetails;
import ro.rentalplatform.rentalrequest.dto.ModerationRequestFilter;
import ro.rentalplatform.rentalrequest.dto.ModerationRequestSummary;
import ro.rentalplatform.rentalrequest.service.RequestModerationService;
import ro.rentalplatform.report.domain.ReportTargetType;
import ro.rentalplatform.report.service.OpenReportCounter;
import ro.rentalplatform.security.CurrentUserProvider;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class AdminRequestServiceImpl implements AdminRequestService {

    private final RequestModerationService moderationService;
    private final OpenReportCounter openReportCounter;
    private final CurrentUserProvider currentUserProvider;

    public AdminRequestServiceImpl(RequestModerationService moderationService,
                                   OpenReportCounter openReportCounter,
                                   CurrentUserProvider currentUserProvider) {
        this.moderationService = moderationService;
        this.openReportCounter = openReportCounter;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AdminRequestSummaryDto> search(AdminRequestSearchCriteria criteria, Pageable pageable) {
        boolean onlyOpenReports = criteria != null && Boolean.TRUE.equals(criteria.hasOpenReports());
        Set<Long> openReportIds = onlyOpenReports
                ? openReportCounter.findTargetIdsWithOpenReports(ReportTargetType.REQUEST)
                : null;

        ModerationRequestFilter filter = criteria == null
                ? new ModerationRequestFilter(null, null, null, null, null, null)
                : new ModerationRequestFilter(
                        criteria.title(),
                        criteria.owner(),
                        criteria.city(),
                        criteria.status(),
                        criteria.hasOpenReports(),
                        openReportIds
                );

        PageResponse<ModerationRequestSummary> page = moderationService.search(filter, pageable);
        List<Long> requestIds = page.items().stream().map(ModerationRequestSummary::id).toList();
        Map<Long, Long> openCounts = openReportCounter.countOpenByTargets(ReportTargetType.REQUEST, requestIds);

        List<AdminRequestSummaryDto> items = page.items().stream()
                .map(summary -> toSummaryDto(summary, openCounts.getOrDefault(summary.id(), 0L)))
                .toList();

        return new PageResponse<>(items, page.page(), page.size(), page.totalElements(), page.totalPages());
    }

    @Override
    @Transactional(readOnly = true)
    public AdminRequestDetailsDto getById(Long id) {
        return toDetailsDto(moderationService.getById(id));
    }

    @Override
    @Transactional
    public void block(Long id, BlockContentRequest request) {
        moderationService.block(id, request.reason(), request.comment(), requireAdminId());
    }

    @Override
    @Transactional
    public void unblock(Long id) {
        moderationService.unblock(id, requireAdminId());
    }

    @Override
    @Transactional
    public void delete(Long id, DeleteContentRequest request) {
        moderationService.delete(id, request.reason(), requireAdminId());
    }

    private Long requireAdminId() {
        return currentUserProvider.getCurrentUserId()
                .orElseThrow(() -> new NotFoundException("Administratorul nu a fost găsit."));
    }

    private static AdminRequestSummaryDto toSummaryDto(ModerationRequestSummary summary, long openReports) {
        return new AdminRequestSummaryDto(
                summary.id(),
                summary.title(),
                new AdminRequestSummaryDto.Tenant(
                        summary.tenant().id(),
                        summary.tenant().firstName(),
                        summary.tenant().lastName(),
                        summary.tenant().email()
                ),
                summary.city(),
                summary.budgetMin(),
                summary.budgetMax(),
                summary.currency(),
                summary.status(),
                summary.createdAt(),
                openReports
        );
    }

    private static AdminRequestDetailsDto toDetailsDto(ModerationRequestDetails details) {
        return new AdminRequestDetailsDto(
                details.id(),
                details.title(),
                details.description(),
                details.desiredType(),
                details.budgetMin(),
                details.budgetMax(),
                details.currency(),
                details.city(),
                details.area(),
                details.rooms(),
                details.desiredFrom(),
                details.status(),
                details.googleMapsUrl(),
                details.centerLatitude(),
                details.centerLongitude(),
                details.radiusKm(),
                new AdminRequestDetailsDto.Tenant(
                        details.tenant().id(),
                        details.tenant().firstName(),
                        details.tenant().lastName(),
                        details.tenant().avatarUrl(),
                        details.tenant().phone(),
                        details.tenant().email()
                ),
                details.createdAt(),
                details.updatedAt(),
                details.blockReason(),
                details.blockComment(),
                details.blockedAt()
        );
    }
}
