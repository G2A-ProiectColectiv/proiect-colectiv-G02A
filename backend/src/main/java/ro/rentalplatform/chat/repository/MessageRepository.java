package ro.rentalplatform.chat.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ro.rentalplatform.chat.domain.Message;

import java.time.Instant;
import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    /** Primul set din istoric: cele mai noi mesaje primele. */
    List<Message> findByConversationIdOrderByIdDesc(Long conversationId, Pageable pageable);

    /** Mesajele mai vechi decât cursorul {@code before} (id-ul celui mai vechi mesaj deja încărcat). */
    List<Message> findByConversationIdAndIdLessThanOrderByIdDesc(Long conversationId, Long before, Pageable pageable);

    boolean existsByConversationId(Long conversationId);

    /** Marchează ca citite toate mesajele primite de {@code readerId} în conversație (CHAT-10). */
    @Modifying
    @Query("""
            update Message m set m.readAt = :now
            where m.conversationId = :conversationId and m.senderId <> :readerId and m.readAt is null
            """)
    int markAllRead(@Param("conversationId") Long conversationId,
                    @Param("readerId") Long readerId,
                    @Param("now") Instant now);

    /** Mesajele necitite primite de utilizator, din conversațiile pe care nu le-a ascuns (CHAT-11). */
    @Query("""
            select count(m) from Message m, Conversation c
            where m.conversationId = c.id
              and (c.tenantId = :userId or c.landlordId = :userId)
              and m.senderId <> :userId and m.readAt is null
              and not exists (select 1 from ConversationUserState s
                               where s.id.conversationId = c.id and s.id.userId = :userId and s.hidden = true)
            """)
    long countUnreadForUser(@Param("userId") Long userId);
}
