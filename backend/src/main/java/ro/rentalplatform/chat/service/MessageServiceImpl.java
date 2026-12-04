package ro.rentalplatform.chat.service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.rentalplatform.chat.domain.Conversation;
import ro.rentalplatform.chat.domain.Message;
import ro.rentalplatform.chat.dto.MessageDto;
import ro.rentalplatform.chat.dto.MessagePageResponse;
import ro.rentalplatform.chat.dto.SendMessageRequest;
import ro.rentalplatform.chat.event.MessageSentEvent;
import ro.rentalplatform.chat.event.MessagesReadEvent;
import ro.rentalplatform.chat.mapper.ChatMapper;
import ro.rentalplatform.chat.policy.ConversationAccess;
import ro.rentalplatform.chat.policy.ConversationAccessPolicy;
import ro.rentalplatform.chat.policy.MessageRateLimiter;
import ro.rentalplatform.chat.repository.ConversationUserStateRepository;
import ro.rentalplatform.chat.repository.MessageRepository;
import ro.rentalplatform.common.exception.ConflictException;
import ro.rentalplatform.common.exception.NotFoundException;
import ro.rentalplatform.location.exception.TooManyRequestsException;
import ro.rentalplatform.security.CurrentUserProvider;

import java.time.Instant;
import java.util.List;

@Service
public class MessageServiceImpl implements MessageService {

    private final MessageRepository messageRepository;
    private final ConversationUserStateRepository stateRepository;
    private final ConversationAccessPolicy accessPolicy;
    private final MessageRateLimiter rateLimiter;
    private final CurrentUserProvider currentUserProvider;
    private final ApplicationEventPublisher eventPublisher;
    private final ChatMapper chatMapper;

    public MessageServiceImpl(MessageRepository messageRepository,
                              ConversationUserStateRepository stateRepository,
                              ConversationAccessPolicy accessPolicy,
                              MessageRateLimiter rateLimiter,
                              CurrentUserProvider currentUserProvider,
                              ApplicationEventPublisher eventPublisher,
                              ChatMapper chatMapper) {
        this.messageRepository = messageRepository;
        this.stateRepository = stateRepository;
        this.accessPolicy = accessPolicy;
        this.rateLimiter = rateLimiter;
        this.currentUserProvider = currentUserProvider;
        this.eventPublisher = eventPublisher;
        this.chatMapper = chatMapper;
    }

    @Override
    @Transactional
    public MessageDto send(Long conversationId, SendMessageRequest request) {
        Long userId = currentUserId();
        ConversationAccess access = accessPolicy.evaluate(conversationId, userId);
        if (!access.canSend()) {
            // Același mesaj generic pentru orice motiv, ca cel blocat să nu afle că a fost blocat (CHAT-13).
            throw new ConflictException("Conversația nu mai acceptă mesaje.");
        }
        if (!rateLimiter.tryAcquire(userId)) {
            throw new TooManyRequestsException("Trimiți prea multe mesaje. Încearcă din nou într-un minut.");
        }

        Conversation conversation = access.conversation();
        Message message = messageRepository.save(new Message(conversationId, userId, request.body()));
        conversation.setLastMessageAt(message.getCreatedAt());
        stateRepository.unhideForAll(conversationId);

        eventPublisher.publishEvent(new MessageSentEvent(
                conversationId, message.getId(), userId, conversation.otherParticipantId(userId)));
        return chatMapper.toMessageDto(message);
    }

    @Override
    @Transactional(readOnly = true)
    public MessagePageResponse history(Long conversationId, Long before, int size) {
        accessPolicy.requireParticipant(conversationId, currentUserId());
        int pageSize = Math.min(Math.max(1, size), MAX_PAGE_SIZE);

        // Se cere un mesaj în plus ca să se știe dacă există pagină mai veche.
        PageRequest page = PageRequest.of(0, pageSize + 1);
        List<Message> found = before == null
                ? messageRepository.findByConversationIdOrderByIdDesc(conversationId, page)
                : messageRepository.findByConversationIdAndIdLessThanOrderByIdDesc(conversationId, before, page);

        boolean hasMore = found.size() > pageSize;
        List<Message> visible = hasMore ? found.subList(0, pageSize) : found;
        Long nextCursor = hasMore ? visible.get(visible.size() - 1).getId() : null;

        return new MessagePageResponse(visible.stream().map(chatMapper::toMessageDto).toList(), nextCursor);
    }

    @Override
    @Transactional
    public void markRead(Long conversationId) {
        Long userId = currentUserId();
        accessPolicy.requireParticipant(conversationId, userId);
        int marked = messageRepository.markAllRead(conversationId, userId, Instant.now());
        if (marked > 0) {
            eventPublisher.publishEvent(new MessagesReadEvent(conversationId, userId));
        }
    }

    private Long currentUserId() {
        return currentUserProvider.getCurrentUserId()
                .orElseThrow(() -> new NotFoundException("Utilizatorul nu a fost găsit."));
    }
}
