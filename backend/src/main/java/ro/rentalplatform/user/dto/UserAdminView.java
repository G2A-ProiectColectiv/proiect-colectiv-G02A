package ro.rentalplatform.user.dto;

import ro.rentalplatform.user.domain.Role;
import ro.rentalplatform.user.domain.UserStatus;

import java.time.Instant;

/** Proiecție a datelor unui utilizator pentru modulul {@code admin}. */
public record UserAdminView(
        Long id,
        String email,
        String firstName,
        String lastName,
        String phone,
        String bio,
        Role role,
        UserStatus status,
        String avatarUrl,
        Instant createdAt
) {
}
