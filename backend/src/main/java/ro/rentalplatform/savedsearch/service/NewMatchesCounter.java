package ro.rentalplatform.savedsearch.service;

import ro.rentalplatform.savedsearch.domain.SavedSearch;

public interface NewMatchesCounter {

    /** Câte anunțuri create după {@code lastSeenAt} se potrivesc filtrelor căutării (CAUT-14). */
    long count(SavedSearch savedSearch);
}
