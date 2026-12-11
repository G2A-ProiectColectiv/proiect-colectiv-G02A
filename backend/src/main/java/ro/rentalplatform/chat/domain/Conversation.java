package ro.rentalplatform.chat.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * O conversație între un chiriaș și un proprietar, legată de exact un anunț sau o cerere.
 * Rândurile se creează prin {@code ConversationRepository} (INSERT … ON CONFLICT DO NOTHING),
 * ca regula „o singură conversație pe pereche și element” să se țină și la cereri simultane.
 */
@Entity
@Table(name = "conversations")
@Getter
@NoArgsConstructor
public class Conversation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false, updatable = false)
    private Long tenantId;

    @Column(name = "landlord_id", nullable = false, updatable = false)
    private Long landlordId;

    @Column(name = "listing_id", updatable = false)
    private Long listingId;

    @Column(name = "request_id", updatable = false)
    private Long requestId;

    @Setter
    @Column(name = "last_message_at", nullable = false)
    private Instant lastMessageAt;

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private Instant createdAt;

    public ConversationTargetType getTargetType() {
        return listingId != null ? ConversationTargetType.LISTING : ConversationTargetType.REQUEST;
    }

    public Long getTargetId() {
        return listingId != null ? listingId : requestId;
    }

    public boolean hasParticipant(Long userId) {
        return userId != null && (userId.equals(tenantId) || userId.equals(landlordId));
    }

    /** Chiriașul pornește contactul pentru un anunț (CHAT-01), proprietarul pentru o cerere (CHAT-02). */
    public Long initiatorId() {
        return listingId != null ? tenantId : landlordId;
    }

    public Long otherParticipantId(Long userId) {
        return userId.equals(tenantId) ? landlordId : tenantId;
    }
}
