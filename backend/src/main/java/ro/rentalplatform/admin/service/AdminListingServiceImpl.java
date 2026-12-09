package ro.rentalplatform.admin.service;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.rentalplatform.admin.dto.AdminListingDetailsDto;
import ro.rentalplatform.admin.dto.AdminListingSearchCriteria;
import ro.rentalplatform.admin.dto.AdminListingSummaryDto;
import ro.rentalplatform.admin.dto.BlockContentRequest;
import ro.rentalplatform.admin.dto.DeleteContentRequest;
import ro.rentalplatform.common.dto.PageResponse;
import ro.rentalplatform.common.exception.NotFoundException;
import ro.rentalplatform.listing.dto.ModerationListingDetails;
import ro.rentalplatform.listing.dto.ModerationListingFilter;
import ro.rentalplatform.listing.dto.ModerationListingSummary;
import ro.rentalplatform.listing.service.ListingModerationService;
import ro.rentalplatform.report.domain.ReportTargetType;
import ro.rentalplatform.report.service.OpenReportCounter;
import ro.rentalplatform.security.CurrentUserProvider;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class AdminListingServiceImpl implements AdminListingService {

    private final ListingModerationService moderationService;
    private final OpenReportCounter openReportCounter;
    private final CurrentUserProvider currentUserProvider;

    public AdminListingServiceImpl(ListingModerationService moderationService,
                                   OpenReportCounter openReportCounter,
                                   CurrentUserProvider currentUserProvider) {
        this.moderationService = moderationService;
        this.openReportCounter = openReportCounter;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AdminListingSummaryDto> search(AdminListingSearchCriteria criteria, Pageable pageable) {
        boolean onlyOpenReports = criteria != null && Boolean.TRUE.equals(criteria.hasOpenReports());
        Set<Long> openReportIds = onlyOpenReports
                ? openReportCounter.findTargetIdsWithOpenReports(ReportTargetType.LISTING)
                : null;

        ModerationListingFilter filter = criteria == null
                ? new ModerationListingFilter(null, null, null, null, null, null)
                : new ModerationListingFilter(
                        criteria.title(),
                        criteria.owner(),
                        criteria.city(),
                        criteria.status(),
                        criteria.hasOpenReports(),
                        openReportIds
                );

        PageResponse<ModerationListingSummary> page = moderationService.search(filter, pageable);
        List<Long> listingIds = page.items().stream().map(ModerationListingSummary::id).toList();
        Map<Long, Long> openCounts = openReportCounter.countOpenByTargets(ReportTargetType.LISTING, listingIds);

        List<AdminListingSummaryDto> items = page.items().stream()
                .map(summary -> toSummaryDto(summary, openCounts.getOrDefault(summary.id(), 0L)))
                .toList();

        return new PageResponse<>(items, page.page(), page.size(), page.totalElements(), page.totalPages());
    }

    @Override
    @Transactional(readOnly = true)
    public AdminListingDetailsDto getById(Long id) {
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

    private static AdminListingSummaryDto toSummaryDto(ModerationListingSummary summary, long openReports) {
        return new AdminListingSummaryDto(
                summary.id(),
                summary.title(),
                new AdminListingSummaryDto.Owner(
                        summary.owner().id(),
                        summary.owner().firstName(),
                        summary.owner().lastName(),
                        summary.owner().email()
                ),
                summary.city(),
                summary.price(),
                summary.currency(),
                summary.status(),
                summary.createdAt(),
                openReports
        );
    }

    private static AdminListingDetailsDto toDetailsDto(ModerationListingDetails details) {
        return new AdminListingDetailsDto(
                details.id(),
                details.title(),
                details.description(),
                details.type(),
                details.price(),
                details.currency(),
                details.rooms(),
                details.bathrooms(),
                details.areaSqm(),
                details.address(),
                details.city(),
                details.amenities(),
                details.availableFrom(),
                details.googleMapsUrl(),
                details.latitude(),
                details.longitude(),
                details.status(),
                details.images(),
                new AdminListingDetailsDto.Owner(
                        details.owner().id(),
                        details.owner().firstName(),
                        details.owner().lastName(),
                        details.owner().avatarUrl(),
                        details.owner().phone(),
                        details.owner().email()
                ),
                details.createdAt(),
                details.updatedAt(),
                details.blockReason(),
                details.blockComment(),
                details.blockedAt()
        );
    }
}
