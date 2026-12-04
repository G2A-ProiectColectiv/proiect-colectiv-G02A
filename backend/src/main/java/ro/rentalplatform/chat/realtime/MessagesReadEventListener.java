package ro.rentalplatform.chat.realtime;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import ro.rentalplatform.chat.event.MessagesReadEvent;
import ro.rentalplatform.chat.service.UnreadMessageCounter;

/** După ce cineva citește o conversație, numărul lui de necitite scade în toate sesiunile lui (CHAT-11). */
@Slf4j
@Component
public class MessagesReadEventListener {

    private final UnreadMessageCounter unreadMessageCounter;
    private final ChatMessagePublisher publisher;

    public MessagesReadEventListener(UnreadMessageCounter unreadMessageCounter, ChatMessagePublisher publisher) {
        this.unreadMessageCounter = unreadMessageCounter;
        this.publisher = publisher;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onMessagesRead(MessagesReadEvent event) {
        try {
            publisher.publishUnreadCount(event.readerId(), unreadMessageCounter.countForUser(event.readerId()));
        } catch (RuntimeException ex) {
            log.warn("Numărul de necitite al utilizatorului {} nu a putut fi trimis", event.readerId(), ex);
        }
    }
}
