package ro.rentalplatform.chat.event;

/** Publicat după salvarea unui mesaj; etapa 2.8 (timp real) îl ascultă. */
public record MessageSentEvent(Long conversationId, Long messageId, Long senderId, Long recipientId) {
}
