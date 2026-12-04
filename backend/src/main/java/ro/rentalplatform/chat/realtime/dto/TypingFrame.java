package ro.rentalplatform.chat.realtime.dto;

import jakarta.validation.constraints.NotNull;

/** Cadrul {@code /app/chat.typing}. */
public record TypingFrame(
        @NotNull(message = "conversationId este obligatoriu.")
        Long conversationId,
        boolean typing
) {
}
