package ro.rentalplatform.admin.dto;

import ro.rentalplatform.user.domain.Role;

import java.time.Instant;

public record AdminUserSummaryDto(
        Long id,
        String email,
        String firstName,
        String lastName,
        String phone,
        Role role,
        String avatarUrl,
        Instant createdAt,
        long listingCount,
        long requestCount
) {
}
