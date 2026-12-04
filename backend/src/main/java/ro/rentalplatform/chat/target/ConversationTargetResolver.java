package ro.rentalplatform.chat.target;

import ro.rentalplatform.chat.domain.ConversationTargetType;

public interface ConversationTargetResolver {

    boolean supports(ConversationTargetType type);

    /**
     * Pentru pornirea unei conversații: verifică rolul și că nu e propriul element (403), iar un element
     * inexistent sau șters dă 404. Nu refuză un element inactiv, doar îl marchează {@code active = false}.
     */
    ConversationTarget resolveForStart(Long targetId, Long currentUserId);

    /** Pentru afișarea unei conversații existente; nu aruncă, un element dispărut apare ca inactiv. */
    ConversationTarget describe(Long targetId);
}
