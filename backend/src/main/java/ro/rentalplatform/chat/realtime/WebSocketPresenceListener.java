package ro.rentalplatform.chat.realtime;

import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;
import ro.rentalplatform.chat.realtime.dto.PresenceDto;
import ro.rentalplatform.chat.repository.ConversationRepository;

import java.security.Principal;

/** Ține {@link PresenceTracker} la zi și anunță partenerii de conversație când cineva intră sau iese online. */
@Component
public class WebSocketPresenceListener {

    private final PresenceTracker presenceTracker;
    private final ConversationRepository conversationRepository;
    private final ChatMessagePublisher publisher;

    public WebSocketPresenceListener(PresenceTracker presenceTracker,
                                     ConversationRepository conversationRepository,
                                     ChatMessagePublisher publisher) {
        this.presenceTracker = presenceTracker;
        this.conversationRepository = conversationRepository;
        this.publisher = publisher;
    }

    @EventListener
    public void onConnected(SessionConnectedEvent event) {
        Principal user = event.getUser();
        if (user == null) {
            return;
        }
        String sessionId = StompHeaderAccessor.wrap(event.getMessage()).getSessionId();
        Long userId = Long.valueOf(user.getName());
        if (presenceTracker.markOnline(userId, sessionId)) {
            announce(userId, true);
        }
    }

    @EventListener
    public void onDisconnected(SessionDisconnectEvent event) {
        presenceTracker.markOffline(event.getSessionId()).ifPresent(userId -> announce(userId, false));
    }

    private void announce(Long userId, boolean online) {
        PresenceDto presence = new PresenceDto(userId, online);
        conversationRepository.findPresenceAudienceIds(userId)
                .forEach(partnerId -> publisher.publishPresence(partnerId, presence));
    }
}
