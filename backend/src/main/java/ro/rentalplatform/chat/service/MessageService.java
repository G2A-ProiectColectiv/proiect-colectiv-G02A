package ro.rentalplatform.chat.service;

import ro.rentalplatform.chat.dto.MessageDto;
import ro.rentalplatform.chat.dto.MessagePageResponse;
import ro.rentalplatform.chat.dto.SendMessageRequest;

public interface MessageService {

    int DEFAULT_PAGE_SIZE = 30;
    int MAX_PAGE_SIZE = 50;

    /** Trimite un mesaj ca utilizatorul curent (CHAT-05); publică {@code MessageSentEvent}. */
    MessageDto send(Long conversationId, SendMessageRequest request);

    /** Istoric cu cursor, cele mai noi primele (CHAT-09); {@code before} lipsește la primul apel. */
    MessagePageResponse history(Long conversationId, Long before, int size);

    /** Marchează ca citite mesajele primite în conversație (CHAT-10). */
    void markRead(Long conversationId);
}
