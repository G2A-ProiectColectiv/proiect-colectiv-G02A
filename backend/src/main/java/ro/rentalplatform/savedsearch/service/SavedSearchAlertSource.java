package ro.rentalplatform.savedsearch.service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Ce au nevoie alertele de la căutările salvate, fără legătură cu utilizatorul curent (alertele rulează în
 * fundal, fără sesiune). Interfață separată de {@link SavedSearchService}, care servește endpoint-urile.
 */
public interface SavedSearchAlertSource {

    /** Căutările cu alertă pornită (frecvența diferită de OFF). O căutare cu filtre ilizibile este omisă. */
    List<AlertableSearch> findAlertable();

    Optional<AlertableSearch> findById(Long id);

    /** Pune frecvența la OFF; operația este idempotentă. Nu șterge căutarea (ALERT-09). */
    void turnOff(Long id);

    void markSent(Long id, Instant sentAt);
}
