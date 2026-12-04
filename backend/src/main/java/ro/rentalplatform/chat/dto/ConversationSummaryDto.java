package ro.rentalplatform.chat.dto;

import java.time.Instant;

public record ConversationSummaryDto(
        Long id,
        TargetDto target,
        ParticipantDto otherParticipant,
        LastMessageDto lastMessage,
        long unreadCount,
        Instant lastMessageAt
) {
}
