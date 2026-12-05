package ro.rentalplatform.alert.matching;

import ro.rentalplatform.listing.event.ListingActivatedEvent;
import ro.rentalplatform.savedsearch.service.AlertableSearch;

import java.util.List;

/** Alege căutările salvate care se potrivesc cu un eveniment; un alt tip de căutare înseamnă un alt matcher. */
public interface SavedSearchMatcher {

    List<AlertableSearch> findMatching(ListingActivatedEvent event);
}
