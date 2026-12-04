package ro.rentalplatform.chat.event;

/** Publicat când un utilizator își marchează mesajele ca citite; numărul lui de necitite s-a schimbat. */
public record MessagesReadEvent(Long conversationId, Long readerId) {
}
