package ro.rentalplatform.admin.dto;

import ro.rentalplatform.user.domain.Role;

import java.time.Instant;

public record AdminUserDto(
        Long id,
        String email,
        String firstName,
        String lastName,
        String phone,
        String bio,
        Role role,
        String avatarUrl,
        Instant createdAt
) {
}
