package ro.rentalplatform.chat.realtime;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import ro.rentalplatform.chat.domain.Conversation;
import ro.rentalplatform.chat.domain.Message;
import ro.rentalplatform.chat.event.MessageSentEvent;
import ro.rentalplatform.chat.mapper.ChatMapper;
import ro.rentalplatform.chat.realtime.dto.RealtimeMessageDto;
import ro.rentalplatform.chat.repository.ConversationRepository;
import ro.rentalplatform.chat.repository.MessageRepository;
import ro.rentalplatform.chat.service.UnreadMessageCounter;

/**
 * Transformă {@link MessageSentEvent} în cadre STOMP: mesajul ajunge la destinatar și la expeditor (confirmare),
 * iar destinatarul primește noul număr de necitite. Rulează după commit; o eroare aici nu afectează trimiterea,
 * care rămâne salvată și disponibilă prin REST.
 */
@Slf4j
@Component
public class MessageSentEventListener {

    private final MessageRepository messageRepository;
    private final ConversationRepository conversationRepository;
    private final UnreadMessageCounter unreadMessageCounter;
    private final ChatMessagePublisher publisher;
    private final ChatMapper chatMapper;

    public MessageSentEventListener(MessageRepository messageRepository,
                                    ConversationRepository conversationRepository,
                                    UnreadMessageCounter unreadMessageCounter,
                                    ChatMessagePublisher publisher,
                                    ChatMapper chatMapper) {
        this.messageRepository = messageRepository;
        this.conversationRepository = conversationRepository;
        this.unreadMessageCounter = unreadMessageCounter;
        this.publisher = publisher;
        this.chatMapper = chatMapper;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onMessageSent(MessageSentEvent event) {
        try {
            Message message = messageRepository.findById(event.messageId()).orElse(null);
            Conversation conversation = conversationRepository.findById(event.conversationId()).orElse(null);
            if (message == null || conversation == null) {
                return;
            }
            RealtimeMessageDto payload = new RealtimeMessageDto(chatMapper.toMessageDto(message),
                    new RealtimeMessageDto.ConversationRef(conversation.getId(), conversation.getLastMessageAt()));

            publisher.publishMessage(event.recipientId(), payload);
            publisher.publishMessage(event.senderId(), payload);
            publisher.publishUnreadCount(event.recipientId(),
                    unreadMessageCounter.countForUser(event.recipientId()));
        } catch (RuntimeException ex) {
            log.warn("Mesajul {} nu a putut fi trimis în timp real", event.messageId(), ex);
        }
    }
}
