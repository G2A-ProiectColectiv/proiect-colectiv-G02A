package ro.rentalplatform.verification.dto;

import jakarta.validation.constraints.Size;

/** Corpul cererii {@code POST /api/admin/verifications/{id}/approve} (VER-08). */
public record ApproveVerificationRequest(
        @Size(max = 100, message = "Numărul cadastral poate avea maximum 100 de caractere.")
        String cadastralNumber
) {
}
