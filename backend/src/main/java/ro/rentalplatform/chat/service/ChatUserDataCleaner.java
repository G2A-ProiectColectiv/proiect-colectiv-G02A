package ro.rentalplatform.chat.service;

import org.springframework.stereotype.Component;
import ro.rentalplatform.chat.repository.ConversationUserStateRepository;
import ro.rentalplatform.user.service.UserDataCleaner;

/**
 * La ștergerea contului se șterg doar stările „ascuns / blocat” ale utilizatorului. Conversațiile și mesajele
 * rămân, anonimizate: autorul apare ca „Utilizator șters” (CHAT-16).
 */
@Component
public class ChatUserDataCleaner implements UserDataCleaner {

    private final ConversationUserStateRepository stateRepository;

    public ChatUserDataCleaner(ConversationUserStateRepository stateRepository) {
        this.stateRepository = stateRepository;
    }

    @Override
    public void cleanUp(Long userId) {
        stateRepository.deleteAllByUserId(userId);
    }
}
