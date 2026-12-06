package ro.rentalplatform.rentalrequest.service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ro.rentalplatform.rentalrequest.domain.RequestStatus;
import ro.rentalplatform.rentalrequest.event.RequestsDeletedEvent;
import ro.rentalplatform.rentalrequest.repository.RentalRequestRepository;
import ro.rentalplatform.user.service.UserDataCleaner;

import java.util.List;

/**
 * La ștergerea unui cont de chiriaș, toate cererile lui devin DELETED (STERG-02).
 * <p>
 * Spring îl înregistrează automat ca {@link UserDataCleaner} bean,
 * deci {@code AccountServiceImpl} îl primește fără nicio modificare.
 */
@Component
public class RentalRequestUserDataCleaner implements UserDataCleaner {

    private final RentalRequestRepository requestRepository;
    private final ApplicationEventPublisher eventPublisher;

    public RentalRequestUserDataCleaner(RentalRequestRepository requestRepository,
                                        ApplicationEventPublisher eventPublisher) {
        this.requestRepository = requestRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public void cleanUp(Long userId) {
        List<Long> ids = requestRepository.findNonDeletedIdsByTenantId(userId);
        if (ids.isEmpty()) {
            return;
        }
        requestRepository.markAllAsDeletedForTenant(userId, RequestStatus.DELETED);
        eventPublisher.publishEvent(new RequestsDeletedEvent(ids));
    }
}
