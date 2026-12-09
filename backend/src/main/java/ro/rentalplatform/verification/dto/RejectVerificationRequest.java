package ro.rentalplatform.verification.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ro.rentalplatform.verification.domain.RejectionReason;

/** Corpul cererii {@code POST /api/admin/verifications/{id}/reject} (VER-10). */
public record RejectVerificationRequest(
        @NotNull(message = "Motivul respingerii este obligatoriu.")
        RejectionReason reason,

        @Size(max = 500, message = "Comentariul poate avea maximum 500 de caractere.")
        String comment
) {
}
