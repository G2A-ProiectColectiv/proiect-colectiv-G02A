package ro.rentalplatform.chat.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ro.rentalplatform.chat.domain.ConversationUserState;
import ro.rentalplatform.chat.domain.ConversationUserStateId;

import java.util.Collection;
import java.util.List;

@Repository
public interface ConversationUserStateRepository extends JpaRepository<ConversationUserState, ConversationUserStateId> {

    List<ConversationUserState> findByIdConversationId(Long conversationId);

    List<ConversationUserState> findByIdUserIdAndIdConversationIdIn(Long userId, Collection<Long> conversationIds);

    /** Conversația ascunsă reapare pentru amândoi când sosește un mesaj nou. */
    @Modifying
    @Query("update ConversationUserState s set s.hidden = false where s.id.conversationId = :conversationId and s.hidden = true")
    int unhideForAll(@Param("conversationId") Long conversationId);

    @Modifying
    @Query("delete from ConversationUserState s where s.id.userId = :userId")
    int deleteAllByUserId(@Param("userId") Long userId);
}
