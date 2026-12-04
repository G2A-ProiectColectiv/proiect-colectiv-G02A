package ro.rentalplatform.chat.dto;

import ro.rentalplatform.chat.domain.ReadOnlyReason;

/** {@code readOnlyReason} este {@code null} când {@code readOnly} este {@code false}. */
public record ConversationDto(
        Long id,
        TargetDto target,
        ParticipantDto otherParticipant,
        boolean readOnly,
        ReadOnlyReason readOnlyReason
) {
}
