package ro.rentalplatform.savedsearch.service;

import org.springframework.stereotype.Service;
import ro.rentalplatform.listing.dto.ListingSearchCriteria;
import ro.rentalplatform.listing.service.ListingSearchService;
import ro.rentalplatform.savedsearch.codec.SavedSearchFilterCodec;
import ro.rentalplatform.savedsearch.domain.SavedSearch;

/** Folosește {@link ListingSearchService}, deci exact aceleași {@code Specification}-uri ca pagina de căutare. */
@Service
public class NewMatchesCounterImpl implements NewMatchesCounter {

    private final ListingSearchService listingSearchService;
    private final SavedSearchFilterCodec filterCodec;

    public NewMatchesCounterImpl(ListingSearchService listingSearchService, SavedSearchFilterCodec filterCodec) {
        this.listingSearchService = listingSearchService;
        this.filterCodec = filterCodec;
    }

    @Override
    public long count(SavedSearch savedSearch) {
        ListingSearchCriteria criteria = filterCodec.toCriteria(savedSearch.getFilters())
                .withCreatedAfter(savedSearch.getLastSeenAt());
        return listingSearchService.count(criteria);
    }
}
