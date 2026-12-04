package ro.rentalplatform.chat.dto;

/** Telefonul și emailul nu apar niciodată (CHAT-16). */
public record ParticipantDto(Long id, String displayName, String avatar, boolean identityVerified) {
}
