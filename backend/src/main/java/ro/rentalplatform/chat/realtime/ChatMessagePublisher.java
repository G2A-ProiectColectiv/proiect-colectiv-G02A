package ro.rentalplatform.chat.realtime;

import ro.rentalplatform.chat.realtime.dto.PresenceDto;
import ro.rentalplatform.chat.realtime.dto.RealtimeMessageDto;

/** Portul prin care logica de chat trimite date către clienți, fără să știe de transport (STOMP). */
public interface ChatMessagePublisher {

    void publishMessage(Long userId, RealtimeMessageDto message);

    void publishUnreadCount(Long userId, long count);

    void publishTyping(Long userId, TypingEvent event);

    void publishPresence(Long userId, PresenceDto presence);
}
