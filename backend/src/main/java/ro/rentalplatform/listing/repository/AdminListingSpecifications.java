package ro.rentalplatform.listing.repository;

import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import ro.rentalplatform.common.search.TextSearch;
import ro.rentalplatform.listing.domain.Listing;
import ro.rentalplatform.listing.domain.ListingStatus;
import ro.rentalplatform.listing.dto.ModerationListingFilter;
import ro.rentalplatform.user.domain.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * Filtre pentru tabelul de anunțuri al administratorului (PADM-05, PADM-06).
 * Spre deosebire de {@link ListingSpecifications}, include toate statusurile (inclusiv {@code BLOCKED} și {@code DELETED}).
 */
public final class AdminListingSpecifications {

    private AdminListingSpecifications() {
    }

    public static Specification<Listing> fromFilter(ModerationListingFilter filter) {
        List<Specification<Listing>> specs = new ArrayList<>();
        specs.add(fetchLandlord());
        if (filter != null) {
            specs.add(hasTitle(filter.title()));
            specs.add(hasOwner(filter.owner()));
            specs.add(inCity(filter.city()));
            specs.add(hasStatus(filter.status()));
            specs.add(withOpenReports(filter.hasOpenReports(), filter.openReportTargetIds()));
        }
        return Specification.allOf(specs.stream().filter(Objects::nonNull).toList());
    }

    private static Specification<Listing> fetchLandlord() {
        return (root, query, cb) -> {
            if (query != null && Long.class != query.getResultType() && long.class != query.getResultType()) {
                root.fetch("landlord", JoinType.LEFT);
            }
            return cb.conjunction();
        };
    }

    public static Specification<Listing> hasTitle(String title) {
        String normalized = TextSearch.normalize(title);
        if (normalized.isEmpty()) {
            return null;
        }
        String pattern = "%" + normalized + "%";
        return (root, query, cb) -> cb.like(TextSearch.normalized(cb, root.get("title")), pattern);
    }

    public static Specification<Listing> hasOwner(String ownerQuery) {
        if (ownerQuery == null || ownerQuery.isBlank()) {
            return null;
        }
        String rawLower = ownerQuery.trim().toLowerCase(Locale.ROOT);
        String emailPattern = "%" + escapeLike(rawLower) + "%";
        String normalized = TextSearch.normalize(ownerQuery);

        return (root, query, cb) -> {
            Join<Listing, User> landlord = root.join("landlord", JoinType.LEFT);
            List<Predicate> matches = new ArrayList<>();
            matches.add(cb.like(cb.lower(landlord.get("email")), emailPattern, '\\'));

            if (!normalized.isEmpty()) {
                String namePattern = "%" + normalized + "%";
                Expression<String> firstLast = cb.concat(
                        cb.concat(landlord.get("firstName"), cb.literal(" ")),
                        landlord.get("lastName")
                );
                Expression<String> lastFirst = cb.concat(
                        cb.concat(landlord.get("lastName"), cb.literal(" ")),
                        landlord.get("firstName")
                );
                matches.add(cb.like(TextSearch.normalized(cb, firstLast), namePattern));
                matches.add(cb.like(TextSearch.normalized(cb, lastFirst), namePattern));
            }
            return cb.or(matches.toArray(Predicate[]::new));
        };
    }

    public static Specification<Listing> inCity(String city) {
        String normalized = TextSearch.normalize(city);
        if (normalized.isEmpty()) {
            return null;
        }
        return (root, query, cb) -> cb.equal(TextSearch.normalized(cb, root.get("city")), normalized);
    }

    public static Specification<Listing> hasStatus(ListingStatus status) {
        if (status == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    public static Specification<Listing> withOpenReports(Boolean hasOpenReports, Set<Long> openReportTargetIds) {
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
