package ro.rentalplatform.alert.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import ro.rentalplatform.alert.domain.AlertDelivery;
import ro.rentalplatform.alert.domain.AlertDeliveryId;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

@Repository
public interface AlertDeliveryRepository extends JpaRepository<AlertDelivery, AlertDeliveryId> {

    /** Înregistrează potrivirea dacă nu există; întoarce 1 dacă a inserat, 0 dacă exista deja (ALERT-05). */
    @Transactional
    @Modifying
    @Query(value = """
            INSERT INTO alert_deliveries (saved_search_id, listing_id, reason, created_at)
            VALUES (:savedSearchId, :listingId, :reason, :createdAt)
            ON CONFLICT (saved_search_id, listing_id) DO NOTHING
            """, nativeQuery = true)
    int insertIfAbsent(@Param("savedSearchId") Long savedSearchId,
                       @Param("listingId") Long listingId,
                       @Param("reason") String reason,
                       @Param("createdAt") Instant createdAt);

    /** Potrivirile netrimise ale unei căutări, cele mai vechi primele. */
    @Query("""
            select d from AlertDelivery d
            where d.id.savedSearchId = :savedSearchId and d.sentAt is null
            order by d.createdAt asc, d.id.listingId asc
            """)
    List<AlertDelivery> findPending(@Param("savedSearchId") Long savedSearchId);

    /** Căutările al căror cel mai vechi rând în așteptare a depășit fereastra de grupare (ALERT-06). */
    @Query("""
            select d.id.savedSearchId from AlertDelivery d
            where d.sentAt is null
            group by d.id.savedSearchId
            having min(d.createdAt) <= :threshold
            """)
    List<Long> findSearchIdsPendingSince(@Param("threshold") Instant threshold);

    /** Căutările cu cel puțin o potrivire netrimisă (pentru rezumatele zilnice și săptămânale). */
    @Query("select distinct d.id.savedSearchId from AlertDelivery d where d.sentAt is null")
    List<Long> findSearchIdsWithPending();

    @Transactional
    @Modifying
    @Query("""
            update AlertDelivery d set d.sentAt = :sentAt
            where d.id.savedSearchId = :savedSearchId and d.id.listingId in :listingIds and d.sentAt is null
            """)
    int markSent(@Param("savedSearchId") Long savedSearchId,
                 @Param("listingIds") Collection<Long> listingIds,
                 @Param("sentAt") Instant sentAt);

    @Transactional
    @Modifying
    @Query("delete from AlertDelivery d where d.id.savedSearchId = :savedSearchId and d.id.listingId in :listingIds")
    int deleteByListingIds(@Param("savedSearchId") Long savedSearchId,
                           @Param("listingIds") Collection<Long> listingIds);
}
