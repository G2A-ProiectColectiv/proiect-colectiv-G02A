package ro.rentalplatform.verification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Corpul cererii {@code POST /api/admin/verifications/{id}/revoke}. */
public record RevokeVerificationRequest(
        @NotBlank(message = "Motivul retragerii este obligatoriu.")
        @Size(max = 500, message = "Motivul retragerii poate avea maximum 500 de caractere.")
        String comment
) {
}
