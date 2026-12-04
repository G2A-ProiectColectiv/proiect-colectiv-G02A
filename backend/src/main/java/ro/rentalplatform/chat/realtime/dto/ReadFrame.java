package ro.rentalplatform.chat.realtime.dto;

import jakarta.validation.constraints.NotNull;

/** Cadrul {@code /app/chat.read}. */
public record ReadFrame(
        @NotNull(message = "conversationId este obligatoriu.")
        Long conversationId
) {
}
