package ro.rentalplatform.admin.dto;

import jakarta.validation.constraints.NotNull;
import ro.rentalplatform.common.domain.BlockReason;

/** Corpul cererii {@code DELETE /api/admin/{listings|requests}/{id}} (PADM-12, PADM-17). */
public record DeleteContentRequest(
        @NotNull(message = "Motivul ștergerii este obligatoriu.")
        BlockReason reason
) {
}
