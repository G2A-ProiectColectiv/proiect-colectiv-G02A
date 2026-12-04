package ro.rentalplatform.chat.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SendMessageRequest(
        @NotBlank(message = "Mesajul nu poate fi gol.")
        @Size(max = 2000, message = "Mesajul poate avea cel mult 2000 de caractere.")
        String body
) {
}
