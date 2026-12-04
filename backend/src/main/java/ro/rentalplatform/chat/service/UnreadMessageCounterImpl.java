package ro.rentalplatform.chat.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.rentalplatform.chat.repository.MessageRepository;

@Service
public class UnreadMessageCounterImpl implements UnreadMessageCounter {

    private final MessageRepository messageRepository;

    public UnreadMessageCounterImpl(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public long countForUser(Long userId) {
        return messageRepository.countUnreadForUser(userId);
    }
}
