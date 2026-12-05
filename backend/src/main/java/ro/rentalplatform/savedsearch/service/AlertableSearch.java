package ro.rentalplatform.savedsearch.service;

import ro.rentalplatform.listing.dto.ListingSearchCriteria;
import ro.rentalplatform.savedsearch.domain.AlertFrequency;

import java.time.Instant;

/** O căutare salvată așa cum o văd alertele: cu filtrele deja citite din JSON, fără date de afișare. */
public record AlertableSearch(
        Long id,
        Long userId,
        String name,
        AlertFrequency frequency,
        ListingSearchCriteria criteria,
        Instant lastSentAt
) {
}
