package ro.rentalplatform.chat.enricher;

import org.springframework.stereotype.Component;
import ro.rentalplatform.chat.dto.ParticipantDto;

import java.util.List;

/**
 * Fără verificarea identității (faza A), participanții apar fără semn. Când există un enricher real,
 * acesta se marchează {@code @Primary} și îl înlocuiește, fără să se modifice {@code ChatMapper}.
 */
@Component
public class NoOpParticipantEnricher implements ParticipantEnricher {

    @Override
    public List<ParticipantDto> enrich(List<ParticipantDto> participants) {
        return participants;
    }
}
