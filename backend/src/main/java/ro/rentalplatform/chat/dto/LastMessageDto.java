package ro.rentalplatform.chat.dto;

import java.time.Instant;

public record LastMessageDto(String body, Long senderId, Instant createdAt) {
}
