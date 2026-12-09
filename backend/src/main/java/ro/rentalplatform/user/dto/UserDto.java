package ro.rentalplatform.user.dto;

public record UserDto(
        Long id,
        String email,
        String firstName,
        String lastName,
        String phone,
        String avatarUrl,
        String bio,
        String role,
        String status,
        boolean identityVerified
) {
    public UserDto(
            Long id,
            String email,
            String firstName,
            String lastName,
            String phone,
            String avatarUrl,
            String bio,
            String role,
            String status
    ) {
        this(id, email, firstName, lastName, phone, avatarUrl, bio, role, status, false);
    }
}
