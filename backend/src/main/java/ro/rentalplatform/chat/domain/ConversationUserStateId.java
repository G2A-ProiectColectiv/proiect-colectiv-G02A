package ro.rentalplatform.chat.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;

@Embeddable
public record ConversationUserStateId(
        @Column(name = "conversation_id") Long conversationId,
        @Column(name = "user_id") Long userId
) implements Serializable {
}
