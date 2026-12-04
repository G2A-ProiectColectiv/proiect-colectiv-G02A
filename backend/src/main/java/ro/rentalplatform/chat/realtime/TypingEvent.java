package ro.rentalplatform.chat.realtime;

/** „Scrie…” trimis celuilalt participant pe {@code /user/queue/typing}. */
public record TypingEvent(Long conversationId, Long userId, boolean typing) {
}
