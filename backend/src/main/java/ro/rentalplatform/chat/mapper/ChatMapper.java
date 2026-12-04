package ro.rentalplatform.chat.mapper;

import org.springframework.stereotype.Component;
import ro.rentalplatform.chat.domain.Message;
import ro.rentalplatform.chat.dto.ConversationDto;
import ro.rentalplatform.chat.dto.MessageDto;
import ro.rentalplatform.chat.dto.ParticipantDto;
import ro.rentalplatform.chat.dto.TargetDto;
import ro.rentalplatform.chat.enricher.ParticipantEnricher;
import ro.rentalplatform.chat.policy.ConversationAccess;
import ro.rentalplatform.chat.target.ConversationTarget;
import ro.rentalplatform.user.domain.UserStatus;
import ro.rentalplatform.user.dto.UserDto;

import java.util.List;

@Component
public class ChatMapper {

    public static final String DELETED_USER_NAME = "Utilizator șters";

    private final ParticipantEnricher participantEnricher;

    public ChatMapper(ParticipantEnricher participantEnricher) {
        this.participantEnricher = participantEnricher;
    }

    public ParticipantDto toParticipant(UserDto user) {
        return toParticipants(List.of(user)).get(0);
    }

    /** Participanții primesc informațiile suplimentare (de exemplu verificarea) printr-un singur apel. */
    public List<ParticipantDto> toParticipants(List<UserDto> users) {
        List<ParticipantDto> participants = users.stream().map(this::basicParticipant).toList();
        return participantEnricher.enrich(participants);
    }

    public TargetDto toTargetDto(ConversationTarget target) {
        return new TargetDto(target.type(), target.id(), target.title(), target.active());
    }

    public MessageDto toMessageDto(Message message) {
        return new MessageDto(message.getId(), message.getConversationId(), message.getSenderId(),
                message.getBody(), message.getCreatedAt(), message.isRead());
    }

    public ConversationDto toConversationDto(ConversationAccess access) {
        return new ConversationDto(
                access.conversation().getId(),
                toTargetDto(access.target()),
                toParticipant(access.otherUser()),
                access.readOnly(),
                access.readOnlyReason());
    }

    private ParticipantDto basicParticipant(UserDto user) {
        if (UserStatus.DELETED.name().equals(user.status())) {
            return new ParticipantDto(user.id(), DELETED_USER_NAME, null, false);
        }
        String name = (user.firstName() + " " + user.lastName()).trim();
        return new ParticipantDto(user.id(), name, user.avatarUrl(), false);
    }
}
