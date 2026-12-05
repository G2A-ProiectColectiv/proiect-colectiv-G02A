package ro.rentalplatform.alert.domain;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * O potrivire între o căutare salvată și un anunț. Cheia primară {@code (căutare, anunț)} garantează că același
 * anunț nu intră de două ori pentru aceeași căutare (ALERT-05). Rândurile se scriu prin
 * {@code AlertDeliveryRepository.insertIfAbsent}; {@code sentAt} nul înseamnă „în așteptare”.
 */
@Entity
@Table(name = "alert_deliveries")
@Getter
@NoArgsConstructor
public class AlertDelivery {

    @EmbeddedId
    private AlertDeliveryId id;

    @Enumerated(EnumType.STRING)
    @Column(name = "reason", nullable = false, length = 20)
    private AlertReason reason;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "sent_at")
    private Instant sentAt;

    public Long savedSearchId() {
        return id.savedSearchId();
    }

    public Long listingId() {
        return id.listingId();
    }
}
