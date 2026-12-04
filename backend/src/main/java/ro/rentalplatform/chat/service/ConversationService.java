package ro.rentalplatform.chat.service;

import org.springframework.data.domain.Pageable;
import ro.rentalplatform.chat.dto.ConversationDto;
import ro.rentalplatform.chat.dto.ConversationSummaryDto;
import ro.rentalplatform.chat.dto.StartConversationRequest;
import ro.rentalplatform.common.dto.PageResponse;

public interface ConversationService {

    /** Pornește sau reia conversația (CHAT-03). */
    StartResult start(StartConversationRequest request);

    /** Conversațiile vizibile ale utilizatorului curent, cele mai recente primele (CHAT-08). */
    PageResponse<ConversationSummaryDto> list(Pageable pageable);

    ConversationDto get(Long id);

    void hide(Long id);

    void block(Long id);

    void unblock(Long id);

    /** @param created {@code true} pentru o conversație nouă (201), {@code false} pentru una existentă (200) */
    record StartResult(ConversationDto conversation, boolean created) {
    }
}
