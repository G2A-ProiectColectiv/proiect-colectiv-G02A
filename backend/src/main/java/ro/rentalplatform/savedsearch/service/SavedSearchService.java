package ro.rentalplatform.savedsearch.service;

import ro.rentalplatform.savedsearch.domain.AlertFrequency;
import ro.rentalplatform.savedsearch.dto.CreateSavedSearchRequest;
import ro.rentalplatform.savedsearch.dto.SavedSearchDto;
import ro.rentalplatform.savedsearch.dto.UpdateSavedSearchRequest;

import java.util.List;

public interface SavedSearchService {

    int MAX_PER_USER = 10;

    /** Căutările utilizatorului curent, cu numărul de anunțuri noi (CAUT-13, CAUT-14). */
    List<SavedSearchDto> list();

    /** A 11-a căutare dă 409 (CAUT-12). */
    SavedSearchDto create(CreateSavedSearchRequest request);

    SavedSearchDto update(Long id, UpdateSavedSearchRequest request);

    SavedSearchDto changeFrequency(Long id, AlertFrequency frequency);

    /** Mută {@code lastSeenAt} la momentul curent, deci {@code newMatches} devine 0. */
    void markSeen(Long id);

    void delete(Long id);
}
