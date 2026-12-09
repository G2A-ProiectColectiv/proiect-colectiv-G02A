package ro.rentalplatform.report.target;

import org.springframework.stereotype.Component;
import ro.rentalplatform.listing.dto.ListingReference;
import ro.rentalplatform.listing.service.ListingService;
import ro.rentalplatform.report.domain.ReportTargetType;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class ListingReportTargetResolver implements ReportTargetResolver {

    private final ListingService listingService;

    public ListingReportTargetResolver(ListingService listingService) {
        this.listingService = listingService;
    }

    @Override
    public boolean supports(ReportTargetType type) {
        return type == ReportTargetType.LISTING;
    }

    @Override
    public Optional<ReportTarget> resolve(Long id) {
        return listingService.findReference(id).map(ListingReportTargetResolver::toTarget);
    }

    @Override
    public Map<Long, ReportTarget> resolveBatch(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Map.of();
        }
        return listingService.findReferences(ids).entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> toTarget(entry.getValue())));
    }

    private static ReportTarget toTarget(ListingReference ref) {
        return new ReportTarget(
                ref.id(),
                ref.landlordId(),
                ref.title(),
                ref.status() != null ? ref.status().name() : null,
                ref.active(),
                ref.deleted()
        );
    }
}
