package ro.rentalplatform.user.repository;

import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import ro.rentalplatform.common.search.TextSearch;
import ro.rentalplatform.user.domain.Role;
import ro.rentalplatform.user.domain.User;
import ro.rentalplatform.user.domain.UserStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Filtre pentru lista de utilizatori din panoul de administrare (ADM-04, ADM-05). */
public final class UserSpecifications {

    private UserSpecifications() {
    }

    public static Specification<User> fromAdminCriteria(String search, Role role) {
        List<Specification<User>> specs = new ArrayList<>();
        specs.add(notAdmin());
        specs.add(notDeleted());
        specs.add(hasRole(role));
        specs.add(search(search));
        return Specification.allOf(specs.stream().filter(Objects::nonNull).toList());
    }

    public static Specification<User> notAdmin() {
        return (root, query, cb) -> cb.notEqual(root.get("role"), Role.ADMIN);
    }

    public static Specification<User> notDeleted() {
        return (root, query, cb) -> cb.notEqual(root.get("status"), UserStatus.DELETED);
    }

    public static Specification<User> hasRole(Role role) {
        if (role == null) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("role"), role);
    }

    public static Specification<User> search(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        String rawLower = text.trim().toLowerCase(Locale.ROOT);
        String emailPattern = "%" + escapeLike(rawLower) + "%";
        String normalized = TextSearch.normalize(text);

        return (root, query, cb) -> {
            List<Predicate> matches = new ArrayList<>();
            matches.add(cb.like(cb.lower(root.get("email")), emailPattern, '\\'));

            if (!normalized.isEmpty()) {
                String namePattern = "%" + normalized + "%";
                Expression<String> firstLast = cb.concat(
                        cb.concat(root.get("firstName"), cb.literal(" ")),
                        root.get("lastName")
                );
                Expression<String> lastFirst = cb.concat(
                        cb.concat(root.get("lastName"), cb.literal(" ")),
                        root.get("firstName")
                );
                matches.add(cb.like(TextSearch.normalized(cb, firstLast), namePattern));
                matches.add(cb.like(TextSearch.normalized(cb, lastFirst), namePattern));
            }
            return cb.or(matches.toArray(Predicate[]::new));
        };
    }

    private static String escapeLike(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
