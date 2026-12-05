package ro.rentalplatform.alert.matching;

import org.springframework.stereotype.Component;
import ro.rentalplatform.common.search.TextSearch;
import ro.rentalplatform.listing.dto.ListingSearchCriteria;
import ro.rentalplatform.listing.dto.ListingSummaryDto;
import ro.rentalplatform.listing.event.ListingActivatedEvent;
import ro.rentalplatform.listing.service.ListingSearchService;
import ro.rentalplatform.savedsearch.service.AlertableSearch;
import ro.rentalplatform.savedsearch.service.SavedSearchAlertSource;

import java.util.List;
import java.util.Optional;

/**
 * Nu are filtre proprii: candidații se aleg ieftin după monedă și oraș, iar potrivirea reală o decide
 * {@link ListingSearchService#matches}, cu aceleași {@code Specification}-uri ca pagina de căutare (ALERT-04).
 * Un filtru nou adăugat în căutare funcționează deci și în alerte, iar un anunț care nu e ACTIVE
 * (de exemplu blocat) nu declanșează nicio alertă.
 */
@Component
public class ListingSavedSearchMatcher implements SavedSearchMatcher {

    private final SavedSearchAlertSource alertSource;
    private final ListingSearchService listingSearchService;

    public ListingSavedSearchMatcher(SavedSearchAlertSource alertSource, ListingSearchService listingSearchService) {
        this.alertSource = alertSource;
        this.listingSearchService = listingSearchService;
    }

    @Override
    public List<AlertableSearch> findMatching(ListingActivatedEvent event) {
        Optional<ListingSummaryDto> active = listingSearchService.findActiveByIds(List.of(event.listingId()))
                .stream().findFirst();
        if (active.isEmpty()) {
            return List.of();
        }
        ListingSummaryDto listing = active.get();

        return alertSource.findAlertable().stream()
                .filter(search -> isCandidate(search.criteria(), listing))
                .filter(search -> listingSearchService.matches(search.criteria(), listing.id()))
                .toList();
    }

    /** Doar o preselecție: o căutare cu altă monedă sau alt oraș nu are cum să se potrivească. */
    private boolean isCandidate(ListingSearchCriteria criteria, ListingSummaryDto listing) {
        if (criteria.currency() != null && criteria.currency() != listing.currency()) {
            return false;
        }
        String wantedCity = TextSearch.normalize(criteria.city());
        return wantedCity.isEmpty() || wantedCity.equals(TextSearch.normalize(listing.city()));
    }
}
