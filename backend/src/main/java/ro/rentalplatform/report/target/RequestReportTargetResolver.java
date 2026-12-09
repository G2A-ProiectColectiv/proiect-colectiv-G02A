package ro.rentalplatform.report.target;

import org.springframework.stereotype.Component;
import ro.rentalplatform.rentalrequest.dto.RentalRequestReference;
import ro.rentalplatform.rentalrequest.service.RentalRequestService;
import ro.rentalplatform.report.domain.ReportTargetType;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class RequestReportTargetResolver implements ReportTargetResolver {

    private final RentalRequestService rentalRequestService;

    public RequestReportTargetResolver(RentalRequestService rentalRequestService) {
        this.rentalRequestService = rentalRequestService;
    }

    @Override
    public boolean supports(ReportTargetType type) {
        return type == ReportTargetType.REQUEST;
    }

    @Override
    public Optional<ReportTarget> resolve(Long id) {
        return rentalRequestService.findReference(id).map(RequestReportTargetResolver::toTarget);
    }

    @Override
    public Map<Long, ReportTarget> resolveBatch(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Map.of();
        }
        return rentalRequestService.findReferences(ids).entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> toTarget(entry.getValue())));
    }

    private static ReportTarget toTarget(RentalRequestReference ref) {
        return new ReportTarget(
                ref.id(),
                ref.tenantId(),
                ref.title(),
                ref.status() != null ? ref.status().name() : null,
                ref.active(),
                ref.deleted()
        );
    }
}
