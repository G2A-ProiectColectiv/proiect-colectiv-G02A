package ro.rentalplatform.chat.enricher;

import ro.rentalplatform.chat.dto.ParticipantDto;

import java.util.List;

/** Completează informațiile despre participanți (de exemplu semnul de identitate verificată, CHAT-20). */
public interface ParticipantEnricher {

    List<ParticipantDto> enrich(List<ParticipantDto> participants);
}
