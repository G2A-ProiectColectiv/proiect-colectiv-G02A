package ro.rentalplatform.chat.realtime;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import ro.rentalplatform.chat.dto.UnreadCountDto;
import ro.rentalplatform.chat.realtime.dto.PresenceDto;
import ro.rentalplatform.chat.realtime.dto.RealtimeMessageDto;

/** Trimite către {@code /user/{id}/queue/…}; numele utilizatorului din STOMP este id-ul lui. */
@Component
public class StompChatMessagePublisher implements ChatMessagePublisher {

    private final SimpMessagingTemplate messagingTemplate;

    public StompChatMessagePublisher(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    public void publishMessage(Long userId, RealtimeMessageDto message) {
        send(userId, "/queue/messages", message);
    }

    @Override
    public void publishUnreadCount(Long userId, long count) {
        send(userId, "/queue/unread", new UnreadCountDto(count));
    }

    @Override
    public void publishTyping(Long userId, TypingEvent event) {
        send(userId, "/queue/typing", event);
    }

    @Override
    public void publishPresence(Long userId, PresenceDto presence) {
        send(userId, "/queue/presence", presence);
    }

    private void send(Long userId, String destination, Object payload) {
        messagingTemplate.convertAndSendToUser(String.valueOf(userId), destination, payload);
    }
}
