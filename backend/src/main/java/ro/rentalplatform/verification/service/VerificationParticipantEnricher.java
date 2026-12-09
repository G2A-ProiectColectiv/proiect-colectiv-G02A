package ro.rentalplatform.verification.service;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import ro.rentalplatform.chat.dto.ParticipantDto;
import ro.rentalplatform.chat.enricher.ParticipantEnricher;

import java.util.List;
import java.util.Map;

/** Completează în lot semnul de identitate verificată pentru participanții din chat (CHAT-20, BADGE-02). */
@Component
@Primary
public class VerificationParticipantEnricher implements ParticipantEnricher {

    private final VerificationStatusProvider statusProvider;

    public VerificationParticipantEnricher(VerificationStatusProvider statusProvider) {
        this.statusProvider = statusProvider;
    }

    @Override
    public List<ParticipantDto> enrich(List<ParticipantDto> participants) {
        if (participants == null || participants.isEmpty()) {
            return List.of();
        }
        List<Long> userIds = participants.stream().map(ParticipantDto::id).toList();
        Map<Long, Boolean> verifiedByUser = statusProvider.areIdentitiesVerified(userIds);

        return participants.stream()
                .map(participant -> new ParticipantDto(
                        participant.id(),
                        participant.displayName(),
                        participant.avatar(),
                        Boolean.TRUE.equals(verifiedByUser.get(participant.id()))
                ))
                .toList();
    }
}
