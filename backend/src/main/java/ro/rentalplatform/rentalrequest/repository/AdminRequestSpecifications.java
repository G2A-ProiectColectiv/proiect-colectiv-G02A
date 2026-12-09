package ro.rentalplatform.rentalrequest.repository;

import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import ro.rentalplatform.common.search.TextSearch;
import ro.rentalplatform.rentalrequest.domain.RentalRequest;
import ro.rentalplatform.rentalrequest.domain.RequestStatus;
import ro.rentalplatform.rentalrequest.dto.ModerationRequestFilter;
import ro.rentalplatform.user.domain.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * Filtre pentru tabelul de cereri al administratorului (PADM-15, PADM-16).
 * Include toate statusurile (inclusiv {@code BLOCKED} și {@code DELETED}).
 */
public final class AdminRequestSpecifications {

    private AdminRequestSpecifications() {
    }

    public static Specification<RentalRequest> fromFilter(ModerationRequestFilter filter) {
        List<Specification<RentalRequest>> specs = new ArrayList<>();
        specs.add(fetchTenant());
        if (filter != null) {
            specs.add(hasTitle(filter.title()));
            specs.add(hasOwner(filter.owner()));
            specs.add(inCity(filter.city()));
            specs.add(hasStatus(filter.status()));
            specs.add(withOpenReports(filter.hasOpenReports(), filter.openReportTargetIds()));
        }
        return Specification.allOf(specs.stream().filter(Objects::nonNull).toList());
    }

    private static Specification<RentalRequest> fetchTenant() {
        return (root, query, cb) -> {
            if (query != null && Long.class != query.getResultType() && long.class != query.getResultType()) {
                root.fetch("tenant", JoinType.LEFT);
            }
            return cb.conjunction();
        };
    }

    public static Specification<RentalRequest> hasTitle(String title) {
        String normalized = TextSearch.normalize(title);
        if (normalized.isEmpty()) {
            return null;
        }
        String pattern = "%" + normalized + "%";
        return (root, query, cb) -> cb.like(TextSearch.normalized(cb, root.get("title")), pattern);
    }

    public static Specification<RentalRequest> hasOwner(String ownerQuery) {
        if (ownerQuery == null || ownerQuery.isBlank()) {
            return null;
        }
        String rawLower = ownerQuery.trim().toLowerCase(Locale.ROOT);
        String emailPattern = "%" + escapeLike(rawLower) + "%";
        String normalized = TextSearch.normalize(ownerQuery);

        return (root, query, cb) -> {
            Join<RentalRequest, User> tenant = root.join("tenant", JoinType.LEFT);
            List<Predicate> matches = new ArrayList<>();
            matches.add(cb.like(cb.lower(tenant.get("email")), emailPattern, '\\'));

            if (!normalized.isEmpty()) {
                String namePattern = "%" + normalized + "%";
                Expression<String> firstLast = cb.concat(
                        cb.concat(tenant.get("firstName"), cb.literal(" ")),
                        tenant.get("lastName")
                );
                Expression<String> lastFirst = cb.concat(
                        cb.concat(tenant.get("lastName"), cb.literal(" ")),
                        tenant.get("firstName")
                );
                matches.add(cb.like(TextSearch.normalized(cb, firstLast), namePattern));
                matches.add(cb.like(TextSearch.normalized(cb, lastFirst), namePattern));
            }
            return cb.or(matches.toArray(Predicate[]::new));
        };
    }

    public static Specification<RentalRequest> inCity(String city) {
        String normalized = TextSearch.normalize(city);
        if (normalized.isEmpty()) {
            return null;
        }
        return (root, query, cb) -> cb.equal(TextSearch.normalized(cb, root.get("city")), normalized);
    }

    public static Specification<RentalRequest> hasStatus(RequestStatus status) {
        if (status == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    public static Specification<RentalRequest> withOpenReports(Boolean hasOpenReports, Set<Long> openReportTargetIds) {
        if (!Boolean.TRUE.equals(hasOpenReports)) {
            return null;
        }
        if (openReportTargetIds == null || openReportTargetIds.isEmpty()) {
            return (root, query, cb) -> cb.disjunction();
        }
        return (root, query, cb) -> root.get("id").in(openReportTargetIds);
    }

    private static String escapeLike(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
