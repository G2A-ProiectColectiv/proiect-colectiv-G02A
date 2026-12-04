package ro.rentalplatform.chat.realtime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import ro.rentalplatform.chat.domain.Conversation;
import ro.rentalplatform.chat.domain.Message;
import ro.rentalplatform.chat.enricher.NoOpParticipantEnricher;
import ro.rentalplatform.chat.event.MessageSentEvent;
import ro.rentalplatform.chat.mapper.ChatMapper;
import ro.rentalplatform.chat.realtime.dto.RealtimeMessageDto;
import ro.rentalplatform.chat.repository.ConversationRepository;
import ro.rentalplatform.chat.repository.MessageRepository;
import ro.rentalplatform.chat.service.UnreadMessageCounter;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MessageSentEventListenerTest {

    private static final long CONVERSATION = 10L;
    private static final long MESSAGE = 20L;
    private static final long SENDER = 1L;
    private static final long RECIPIENT = 2L;

    private MessageRepository messageRepository;
    private ConversationRepository conversationRepository;
    private UnreadMessageCounter counter;
    private ChatMessagePublisher publisher;
    private MessageSentEventListener listener;

    @BeforeEach
    void setUp() {
        messageRepository = mock(MessageRepository.class);
        conversationRepository = mock(ConversationRepository.class);
        counter = mock(UnreadMessageCounter.class);
        publisher = mock(ChatMessagePublisher.class);
        listener = new MessageSentEventListener(messageRepository, conversationRepository, counter, publisher,
                new ChatMapper(new NoOpParticipantEnricher()));

        Message message = new Message(CONVERSATION, SENDER, "salut");
        ReflectionTestUtils.setField(message, "id", MESSAGE);
        ReflectionTestUtils.setField(message, "createdAt", Instant.now());
        Conversation conversation = new Conversation();
        ReflectionTestUtils.setField(conversation, "id", CONVERSATION);
        ReflectionTestUtils.setField(conversation, "lastMessageAt", Instant.now());
        when(messageRepository.findById(MESSAGE)).thenReturn(Optional.of(message));
        when(conversationRepository.findById(CONVERSATION)).thenReturn(Optional.of(conversation));
        when(counter.countForUser(RECIPIENT)).thenReturn(3L);
    }

    private MessageSentEvent event() {
        return new MessageSentEvent(CONVERSATION, MESSAGE, SENDER, RECIPIENT);
    }

    @Test
    void messageGoesToRecipientAndSenderAndRecipientGetsUnreadCount() {
        listener.onMessageSent(event());

        ArgumentCaptor<RealtimeMessageDto> payload = ArgumentCaptor.forClass(RealtimeMessageDto.class);
        verify(publisher).publishMessage(eq(RECIPIENT), payload.capture());
        verify(publisher).publishMessage(eq(SENDER), any());
        verify(publisher).publishUnreadCount(RECIPIENT, 3L);
        verify(publisher, never()).publishUnreadCount(eq(SENDER), org.mockito.ArgumentMatchers.anyLong());
        assertEquals("salut", payload.getValue().message().body());
        assertEquals(CONVERSATION, payload.getValue().conversation().id());
    }

    @Test
    void publishingFailureDoesNotPropagate() {
        doThrow(new IllegalStateException("broker down")).when(publisher).publishMessage(eq(RECIPIENT), any());

        assertDoesNotThrow(() -> listener.onMessageSent(event()));
    }
}
