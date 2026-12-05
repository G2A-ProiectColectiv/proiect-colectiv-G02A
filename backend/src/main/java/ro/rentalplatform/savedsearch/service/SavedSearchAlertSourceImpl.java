package ro.rentalplatform.savedsearch.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.rentalplatform.savedsearch.codec.SavedSearchFilterCodec;
import ro.rentalplatform.savedsearch.domain.AlertFrequency;
import ro.rentalplatform.savedsearch.domain.SavedSearch;
import ro.rentalplatform.savedsearch.repository.SavedSearchRepository;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@Service
public class SavedSearchAlertSourceImpl implements SavedSearchAlertSource {

    private final SavedSearchRepository repository;
    private final SavedSearchFilterCodec filterCodec;

    public SavedSearchAlertSourceImpl(SavedSearchRepository repository, SavedSearchFilterCodec filterCodec) {
        this.repository = repository;
        this.filterCodec = filterCodec;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AlertableSearch> findAlertable() {
        return Arrays.stream(AlertFrequency.values())
                .filter(frequency -> frequency != AlertFrequency.OFF)
                .flatMap(frequency -> repository.findByFrequency(frequency).stream())
                .map(this::toAlertable)
                .filter(Objects::nonNull)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AlertableSearch> findById(Long id) {
        return repository.findById(id).map(this::toAlertable);
    }

    @Override
    @Transactional
    public void turnOff(Long id) {
        repository.findById(id).ifPresent(search -> search.setFrequency(AlertFrequency.OFF));
    }

    @Override
    @Transactional
    public void markSent(Long id, Instant sentAt) {
        repository.findById(id).ifPresent(search -> search.setLastSentAt(sentAt));
    }

    private AlertableSearch toAlertable(SavedSearch search) {
        try {
            return new AlertableSearch(search.getId(), search.getUserId(), search.getName(), search.getFrequency(),
                    filterCodec.toCriteria(search.getFilters()), search.getLastSentAt());
        } catch (RuntimeException ex) {
            // O căutare cu filtre ilizibile nu trebuie să oprească alertele celorlalte.
            log.warn("Căutarea salvată {} are filtre ilizibile și este omisă din alerte", search.getId(), ex);
            return null;
        }
    }
}
