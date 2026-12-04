package ro.rentalplatform.chat.domain;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Starea unei conversații pentru un utilizator: ascunsă din listă (CHAT-14) sau blocată (CHAT-13). */
@Entity
@Table(name = "conversation_user_state")
@Getter
@NoArgsConstructor
public class ConversationUserState {

    @EmbeddedId
    private ConversationUserStateId id;

    @Setter
    @Column(name = "hidden", nullable = false)
    private boolean hidden;

    @Setter
    @Column(name = "blocked", nullable = false)
    private boolean blocked;

    public ConversationUserState(Long conversationId, Long userId) {
        this.id = new ConversationUserStateId(conversationId, userId);
    }
}
