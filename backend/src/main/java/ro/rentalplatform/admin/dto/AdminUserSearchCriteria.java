package ro.rentalplatform.admin.dto;

import ro.rentalplatform.user.domain.Role;

public record AdminUserSearchCriteria(
        String search,
        Role role
) {
}
