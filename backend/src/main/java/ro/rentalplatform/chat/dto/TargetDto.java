package ro.rentalplatform.chat.dto;

import ro.rentalplatform.chat.domain.ConversationTargetType;

public record TargetDto(ConversationTargetType type, Long id, String title, boolean active) {
}
