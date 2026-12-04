package ro.rentalplatform.chat;

import org.junit.jupiter.api.Test;
import ro.rentalplatform.chat.dto.ParticipantDto;
import ro.rentalplatform.chat.enricher.NoOpParticipantEnricher;
import ro.rentalplatform.chat.enricher.ParticipantEnricher;
import ro.rentalplatform.chat.mapper.ChatMapper;
import ro.rentalplatform.user.dto.UserDto;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ParticipantEnricherTest {

    private static UserDto user(Long id, String status) {
        return new UserDto(id, "a@b.ro", "Ion", "Popescu", "0712345678", "/uploads/a.png", null, "LANDLORD", status);
    }

    @Test
    void withoutVerificationParticipantsHaveNoBadge() {
        ChatMapper mapper = new ChatMapper(new NoOpParticipantEnricher());

        ParticipantDto participant = mapper.toParticipant(user(1L, "ACTIVE"));

        assertEquals("Ion Popescu", participant.displayName());
        assertFalse(participant.identityVerified());
    }

    @Test
    void anotherEnricherCanAddTheBadgeWithoutChangingTheMapper() {
        ParticipantEnricher verifying = participants -> participants.stream()
                .map(p -> new ParticipantDto(p.id(), p.displayName(), p.avatar(), true))
                .toList();
        ChatMapper mapper = new ChatMapper(verifying);

        List<ParticipantDto> participants = mapper.toParticipants(List.of(user(1L, "ACTIVE")));

        assertTrue(participants.get(0).identityVerified());
    }

    @Test
    void deletedUserIsShownAnonymously() {
        ChatMapper mapper = new ChatMapper(new NoOpParticipantEnricher());

        ParticipantDto participant = mapper.toParticipant(user(1L, "DELETED"));

        assertEquals("Utilizator șters", participant.displayName());
        assertEquals(null, participant.avatar());
    }
}
