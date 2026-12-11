package ro.rentalplatform.chat.realtime;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import org.springframework.stereotype.Service;
import ro.rentalplatform.chat.domain.Conversation;
import ro.rentalplatform.chat.policy.ConversationAccessPolicy;
import ro.rentalplatform.common.exception.NotFoundException;
import ro.rentalplatform.security.CurrentUserProvider;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TypingServiceImpl implements TypingService {

    static final int SIGNALS_PER_SECOND = 5;

    private final ConversationAccessPolicy accessPolicy;
    private final ChatMessagePublisher publisher;
    private final CurrentUserProvider currentUserProvider;
    private final Map<Long, Bucket> buckets = new ConcurrentHashMap<>();

    public TypingServiceImpl(ConversationAccessPolicy accessPolicy,
                             ChatMessagePublisher publisher,
                             CurrentUserProvider currentUserProvider) {
        this.accessPolicy = accessPolicy;
        this.publisher = publisher;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    public void signal(Long conversationId, boolean typing) {
        Long userId = currentUserProvider.getCurrentUserId()
                .orElseThrow(() -> new NotFoundException("Utilizatorul nu a fost găsit."));
        Conversation conversation = accessPolicy.requireParticipant(conversationId, userId);

        // „A încetat să scrie” trece mereu; doar „scrie…” se limitează.
        if (typing && !buckets.computeIfAbsent(userId, id -> newBucket()).tryConsume(1)) {
            return;
        }
        Long recipientId = conversation.otherParticipantId(userId);
        // Înainte de primul mesaj, cel contactat nu trebuie să afle nici că i se scrie.
        if (!accessPolicy.isVisibleTo(conversation, recipientId)) {
            return;
        }
        publisher.publishTyping(recipientId, new TypingEvent(conversationId, userId, typing));
    }

    private Bucket newBucket() {
        Bandwidth limit = Bandwidth.builder()
                .capacity(SIGNALS_PER_SECOND)
                .refillGreedy(SIGNALS_PER_SECOND, Duration.ofSeconds(1))
                .build();
        return Bucket.builder().addLimit(limit).build();
    }
}
