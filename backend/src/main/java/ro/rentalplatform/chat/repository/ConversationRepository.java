package ro.rentalplatform.chat.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ro.rentalplatform.chat.domain.Conversation;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    Optional<Conversation> findByListingIdAndTenantIdAndLandlordId(Long listingId, Long tenantId, Long landlordId);

    Optional<Conversation> findByRequestIdAndTenantIdAndLandlordId(Long requestId, Long tenantId, Long landlordId);

    /** Creează conversația dacă nu există; întoarce 1 dacă a inserat, 0 dacă exista deja. */
    @Modifying
    @Query(value = """
            INSERT INTO conversations (tenant_id, landlord_id, listing_id)
            VALUES (:tenantId, :landlordId, :listingId)
            ON CONFLICT (listing_id, tenant_id, landlord_id) WHERE listing_id IS NOT NULL DO NOTHING
            """, nativeQuery = true)
    int insertForListing(@Param("tenantId") Long tenantId,
                         @Param("landlordId") Long landlordId,
                         @Param("listingId") Long listingId);

    @Modifying
    @Query(value = """
            INSERT INTO conversations (tenant_id, landlord_id, request_id)
            VALUES (:tenantId, :landlordId, :requestId)
            ON CONFLICT (request_id, tenant_id, landlord_id) WHERE request_id IS NOT NULL DO NOTHING
            """, nativeQuery = true)
    int insertForRequest(@Param("tenantId") Long tenantId,
                         @Param("landlordId") Long landlordId,
                         @Param("requestId") Long requestId);

    /**
     * Conversațiile vizibile ale utilizatorului, cu ultimul mesaj și numărul de necitite, într-o singură
     * interogare (CHAT-08), cele mai recente primele. Nu apar cele ascunse și nici cele fără niciun mesaj
     * pornite de celălalt participant (vezi {@code Conversation#initiatorId()}).
     */
    @Query(value = """
            select c.id as id, c.tenantId as tenantId, c.landlordId as landlordId,
                   c.listingId as listingId, c.requestId as requestId, c.lastMessageAt as lastMessageAt,
                   m.body as lastMessageBody, m.senderId as lastMessageSenderId,
                   m.createdAt as lastMessageCreatedAt,
                   (select count(u) from Message u
                     where u.conversationId = c.id and u.senderId <> :userId and u.readAt is null) as unreadCount
            from Conversation c
            left join Message m on m.id = (select max(m2.id) from Message m2 where m2.conversationId = c.id)
            where (c.tenantId = :userId or c.landlordId = :userId)
              and (m.id is not null
                   or (c.listingId is not null and c.tenantId = :userId)
                   or (c.requestId is not null and c.landlordId = :userId))
              and not exists (select 1 from ConversationUserState s
                               where s.id.conversationId = c.id and s.id.userId = :userId and s.hidden = true)
            order by c.lastMessageAt desc, c.id desc
            """,
            countQuery = """
            select count(c) from Conversation c
            where (c.tenantId = :userId or c.landlordId = :userId)
              and (exists (select 1 from Message m where m.conversationId = c.id)
                   or (c.listingId is not null and c.tenantId = :userId)
                   or (c.requestId is not null and c.landlordId = :userId))
              and not exists (select 1 from ConversationUserState s
                               where s.id.conversationId = c.id and s.id.userId = :userId and s.hidden = true)
            """)
    Page<ConversationSummaryProjection> findSummaries(@Param("userId") Long userId, Pageable pageable);

    /**
     * Partenerii din conversațiile pe care {@code userId} le poate vedea: doar despre ei poate afla
     * dacă sunt online.
     */
    @Query("""
            select distinct case when c.tenantId = :userId then c.landlordId else c.tenantId end
            from Conversation c
            where (c.tenantId = :userId or c.landlordId = :userId)
              and (exists (select 1 from Message m where m.conversationId = c.id)
                   or (c.listingId is not null and c.tenantId = :userId)
                   or (c.requestId is not null and c.landlordId = :userId))
            """)
    List<Long> findPartnerIds(@Param("userId") Long userId);

    /**
     * Partenerii care pot vedea o conversație cu {@code userId}: doar ei sunt anunțați când intră sau iese
     * online. Cine a fost contactat, dar n-a primit niciun mesaj, nu face parte dintre ei.
     */
    @Query("""
            select distinct case when c.tenantId = :userId then c.landlordId else c.tenantId end
            from Conversation c
            where (c.tenantId = :userId or c.landlordId = :userId)
              and (exists (select 1 from Message m where m.conversationId = c.id)
                   or (c.listingId is not null and c.landlordId = :userId)
                   or (c.requestId is not null and c.tenantId = :userId))
            """)
    List<Long> findPresenceAudienceIds(@Param("userId") Long userId);
}
