package ro.rentalplatform.chat.policy;

import ro.rentalplatform.chat.domain.Conversation;
import ro.rentalplatform.chat.domain.ReadOnlyReason;
import ro.rentalplatform.chat.target.ConversationTarget;
import ro.rentalplatform.user.dto.UserDto;

/**
 * Conversația așa cum o poate folosi un anumit participant.
 *
 * @param readOnlyReason motivul pentru care participantul vede conversația doar pentru citire, sau {@code null}
 * @param blockedByOther celălalt participant a blocat conversația; nu se arată, doar trimiterea este refuzată (CHAT-13)
 */
public record ConversationAccess(
        Conversation conversation,
        ConversationTarget target,
        UserDto otherUser,
        ReadOnlyReason readOnlyReason,
        boolean blockedByOther
) {

    public boolean readOnly() {
        return readOnlyReason != null;
    }

    public boolean canSend() {
        return readOnlyReason == null && !blockedByOther;
    }
}
