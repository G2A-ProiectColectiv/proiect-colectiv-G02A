package ro.rentalplatform.savedsearch.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import ro.rentalplatform.common.domain.OwnedResource;

import java.time.Instant;

/**
 * O căutare salvată de un chiriaș. Filtrele se păstrează ca JSON și se citesc doar prin
 * {@code SavedSearchFilterCodec}, care le validează cu aceleași reguli ca endpoint-ul de căutare.
 */
@Entity
@Table(name = "saved_searches")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
public class SavedSearch implements OwnedResource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private Long userId;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "filters", nullable = false, columnDefinition = "jsonb")
    private String filters;

    @Column(name = "sort", length = 30)
    private String sort;

    @Enumerated(EnumType.STRING)
    @Column(name = "frequency", nullable = false, length = 10)
    private AlertFrequency frequency = AlertFrequency.OFF;

    /** Anunțurile create după acest moment sunt „noi” pentru căutare (CAUT-14). */
    @Column(name = "last_seen_at", nullable = false)
    private Instant lastSeenAt;

    /** Ultima alertă trimisă; folosit de etapa 2.10. */
    @Column(name = "last_sent_at")
    private Instant lastSentAt;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Override
    public Long getOwnerId() {
        return userId;
    }
}
