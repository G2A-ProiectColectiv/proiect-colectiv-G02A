package ro.rentalplatform.chat.realtime.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Cadrul {@code /app/chat.send}: aceleași reguli ca la {@code POST …/messages}. */
public record SendFrame(
        @NotNull(message = "conversationId este obligatoriu.")
        Long conversationId,
        @NotBlank(message = "Mesajul nu poate fi gol.")
        @Size(max = 2000, message = "Mesajul poate avea cel mult 2000 de caractere.")
        String body
) {
}
