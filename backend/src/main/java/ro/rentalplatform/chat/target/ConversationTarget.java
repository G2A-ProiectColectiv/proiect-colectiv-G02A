package ro.rentalplatform.chat.target;

import ro.rentalplatform.chat.domain.ConversationTargetType;

/**
 * Elementul la care se referă o conversație. {@code tenantId} și {@code landlordId} sunt completate la
 * pornirea unei conversații; la simpla descriere a unui element existent pot fi {@code null}.
 * Un element inactiv (blocat, șters, închiriat…) nu închide conversația, doar o marchează (CHAT-17).
 */
public record ConversationTarget(
        ConversationTargetType type,
        Long id,
        String title,
        boolean active,
        Long tenantId,
        Long landlordId
) {
}
