package ro.rentalplatform.savedsearch;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import ro.rentalplatform.listing.dto.ListingSearchCriteria;
import ro.rentalplatform.listing.service.ListingSearchService;
import ro.rentalplatform.savedsearch.codec.ListingFilterCodec;
import ro.rentalplatform.savedsearch.domain.SavedSearch;
import ro.rentalplatform.savedsearch.service.NewMatchesCounterImpl;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class NewMatchesCounterImplTest {

    @Test
    void countsWithTheSavedFiltersAndOnlyListingsCreatedSinceLastSeen() {
        ListingSearchService searchService = mock(ListingSearchService.class);
        ListingFilterCodec codec = new ListingFilterCodec(Validation.buildDefaultValidatorFactory().getValidator());
        NewMatchesCounterImpl counter = new NewMatchesCounterImpl(searchService, codec);

        Instant lastSeen = Instant.parse("2026-12-01T10:00:00Z");
        SavedSearch search = new SavedSearch();
        search.setFilters(codec.toJson(Map.of("city", "Cluj-Napoca", "currency", "EUR")));
        search.setLastSeenAt(lastSeen);
        when(searchService.count(org.mockito.ArgumentMatchers.any())).thenReturn(4L);

        assertEquals(4, counter.count(search));

        ArgumentCaptor<ListingSearchCriteria> captured = ArgumentCaptor.forClass(ListingSearchCriteria.class);
        verify(searchService).count(captured.capture());
        assertEquals("Cluj-Napoca", captured.getValue().city());
        assertEquals(lastSeen, captured.getValue().createdAfter());
    }
}
