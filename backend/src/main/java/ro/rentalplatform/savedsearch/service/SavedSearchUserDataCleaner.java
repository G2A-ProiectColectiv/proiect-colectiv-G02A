package ro.rentalplatform.savedsearch.service;

import org.springframework.stereotype.Component;
import ro.rentalplatform.savedsearch.repository.SavedSearchRepository;
import ro.rentalplatform.user.service.UserDataCleaner;

/** La ștergerea contului se șterg și căutările salvate (CAUT-15). */
@Component
public class SavedSearchUserDataCleaner implements UserDataCleaner {

    private final SavedSearchRepository repository;

    public SavedSearchUserDataCleaner(SavedSearchRepository repository) {
        this.repository = repository;
    }

    @Override
    public void cleanUp(Long userId) {
        repository.deleteAllByUserId(userId);
    }
}
