package ro.rentalplatform.chat.policy;

import org.springframework.stereotype.Component;
import ro.rentalplatform.chat.domain.Conversation;
import ro.rentalplatform.chat.domain.ConversationUserState;
import ro.rentalplatform.chat.domain.ReadOnlyReason;
import ro.rentalplatform.chat.repository.ConversationRepository;
import ro.rentalplatform.chat.repository.ConversationUserStateRepository;
import ro.rentalplatform.chat.target.ConversationTarget;
import ro.rentalplatform.chat.target.ConversationTargetResolvers;
import ro.rentalplatform.common.exception.NotFoundException;
import ro.rentalplatform.user.domain.UserStatus;
import ro.rentalplatform.user.dto.UserDto;
import ro.rentalplatform.user.service.UserService;

import java.util.List;

/**
 * Cine are acces la o conversație (doar participanții; altfel 404, CHAT-04) și când aceasta devine doar
 * pentru citire (blocată, utilizator șters sau țintă inactivă).
 */
@Component
public class ConversationAccessPolicy {

    private static final String NOT_FOUND = "Conversația nu a fost găsită.";

    private final ConversationRepository conversationRepository;
    private final ConversationUserStateRepository stateRepository;
    private final ConversationTargetResolvers targetResolvers;
    private final UserService userService;

    public ConversationAccessPolicy(ConversationRepository conversationRepository,
                                    ConversationUserStateRepository stateRepository,
                                    ConversationTargetResolvers targetResolvers,
                                    UserService userService) {
        this.conversationRepository = conversationRepository;
        this.stateRepository = stateRepository;
        this.targetResolvers = targetResolvers;
        this.userService = userService;
    }

    /** Conversația inexistentă și cea a altcuiva dau același 404, ca să nu se afle că există. */
    public Conversation requireParticipant(Long conversationId, Long userId) {
        return conversationRepository.findById(conversationId)
                .filter(conversation -> conversation.hasParticipant(userId))
                .orElseThrow(() -> new NotFoundException(NOT_FOUND));
    }

    public ConversationAccess evaluate(Long conversationId, Long userId) {
        Conversation conversation = requireParticipant(conversationId, userId);
        Long otherId = conversation.otherParticipantId(userId);

        UserDto other = userService.getById(otherId);
        ConversationTarget target = targetResolvers.forType(conversation.getTargetType())
                .describe(conversation.getTargetId());

        List<ConversationUserState> states = stateRepository.findByIdConversationId(conversationId);
        boolean blockedByMe = isBlockedBy(states, userId);
        boolean blockedByOther = isBlockedBy(states, otherId);

        return new ConversationAccess(conversation, target, other,
                readOnlyReason(blockedByMe, other, target), blockedByOther);
    }

    private ReadOnlyReason readOnlyReason(boolean blockedByMe, UserDto other, ConversationTarget target) {
        if (blockedByMe) {
            return ReadOnlyReason.BLOCKED_BY_ME;
        }
        if (UserStatus.DELETED.name().equals(other.status())) {
            return ReadOnlyReason.USER_DELETED;
        }
        if (!target.active()) {
            return ReadOnlyReason.TARGET_INACTIVE;
        }
        return null;
    }

    private boolean isBlockedBy(List<ConversationUserState> states, Long userId) {
        return states.stream()
                .anyMatch(state -> state.getId().userId().equals(userId) && state.isBlocked());
    }
}
