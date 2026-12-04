package ro.rentalplatform.chat.realtime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.rentalplatform.chat.realtime.dto.PresenceDto;
import ro.rentalplatform.chat.repository.ConversationRepository;
import ro.rentalplatform.common.exception.BadRequestException;
import ro.rentalplatform.common.exception.FieldErrorDto;
import ro.rentalplatform.common.exception.NotFoundException;
import ro.rentalplatform.security.CurrentUserProvider;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class PresenceServiceImpl implements PresenceService {

    private final ConversationRepository conversationRepository;
    private final PresenceTracker presenceTracker;
    private final CurrentUserProvider currentUserProvider;

    public PresenceServiceImpl(ConversationRepository conversationRepository,
                               PresenceTracker presenceTracker,
                               CurrentUserProvider currentUserProvider) {
        this.conversationRepository = conversationRepository;
        this.presenceTracker = presenceTracker;
        this.currentUserProvider = currentUserProvider;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PresenceDto> presenceOf(Collection<Long> userIds) {
        if (userIds == null || userIds.isEmpty() || userIds.size() > MAX_USER_IDS) {
            String message = "userIds trebuie să conțină între 1 și " + MAX_USER_IDS + " valori.";
            throw new BadRequestException(message, List.of(new FieldErrorDto("userIds", message)));
        }
        Long currentUserId = currentUserProvider.getCurrentUserId()
                .orElseThrow(() -> new NotFoundException("Utilizatorul nu a fost găsit."));

        Set<Long> partners = new LinkedHashSet<>(conversationRepository.findPartnerIds(currentUserId));
        return new LinkedHashSet<>(userIds).stream()
                .filter(partners::contains)
                .map(id -> new PresenceDto(id, presenceTracker.isOnline(id)))
                .toList();
    }
}
