package ro.rentalplatform.chat.realtime.dto;

import ro.rentalplatform.chat.dto.MessageDto;

import java.time.Instant;

/** Ce primește clientul pe {@code /user/queue/messages}: mesajul și starea conversației lui. */
public record RealtimeMessageDto(MessageDto message, ConversationRef conversation) {

    public record ConversationRef(Long id, Instant lastMessageAt) {
    }
}
