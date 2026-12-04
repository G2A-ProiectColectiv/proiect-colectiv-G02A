package ro.rentalplatform.chat.dto;

import java.time.Instant;

public record MessageDto(Long id, Long conversationId, Long senderId, String body, Instant createdAt, boolean read) {
}
