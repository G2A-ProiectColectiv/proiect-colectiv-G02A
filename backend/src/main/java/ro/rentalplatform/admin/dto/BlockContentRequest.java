package ro.rentalplatform.admin.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ro.rentalplatform.common.domain.BlockReason;

/** Corpul cererii {@code POST /api/admin/{listings|requests}/{id}/block} (PADM-08, PADM-17). */
public record BlockContentRequest(
        @NotNull(message = "Motivul blocării este obligatoriu.")
        BlockReason reason,

        @Size(max = 500, message = "Comentariul poate avea maximum 500 de caractere.")
        String comment
) {
}
