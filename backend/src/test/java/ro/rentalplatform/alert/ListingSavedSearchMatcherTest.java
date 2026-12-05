package ro.rentalplatform.alert;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import ro.rentalplatform.alert.matching.SavedSearchMatcher;
import ro.rentalplatform.listing.domain.Currency;
import ro.rentalplatform.listing.domain.Listing;
import ro.rentalplatform.listing.domain.ListingStatus;
import ro.rentalplatform.listing.event.ListingActivatedEvent;
import ro.rentalplatform.listing.repository.ListingRepository;
import ro.rentalplatform.listing.service.ListingSearchService;
import ro.rentalplatform.savedsearch.service.AlertableSearch;
import ro.rentalplatform.savedsearch.service.SavedSearchAlertSource;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** ALERT-04: alerta și pagina de căutare folosesc aceleași filtre, deci dau același rezultat. */
class ListingSavedSearchMatcherTest extends AlertTestSupport {

    @Autowired
    private SavedSearchMatcher matcher;
    @Autowired
    private ListingSearchService searchService;
    @Autowired
    private SavedSearchAlertSource alertSource;
    @Autowired
    private ListingRepository listingRepository;

    private Set<String> matchingNames(long listingId) {
        return matcher.findMatching(new ListingActivatedEvent(listingId, ListingActivatedEvent.Reason.NEW))
                .stream().map(AlertableSearch::name).collect(Collectors.toSet());
    }

    @Test
    void matchesExactlyTheSearchesThatWouldReturnTheListing() throws Exception {
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        createSearch(tenant, "Cluj EUR", "{ \"city\": \"Cluj-Napoca\", \"currency\": \"EUR\" }", "INSTANT");
        createSearch(tenant, "Cluj RON", "{ \"city\": \"Cluj-Napoca\", \"currency\": \"RON\" }", "INSTANT");
        createSearch(tenant, "București", "{ \"city\": \"București\" }", "DAILY");
        createSearch(tenant, "Oriunde", "{}", "WEEKLY");
        createSearch(tenant, "Ieftin", "{ \"maxPrice\": 300, \"currency\": \"EUR\" }", "INSTANT");
        createSearch(tenant, "Fără alertă", "{ \"city\": \"Cluj-Napoca\" }", "OFF");
        Thread.sleep(300); // anunțurile de mai jos nu există încă; orice potrivire async ar fi oricum goală

        long listing = createListing(landlord, "Cluj-Napoca", "EUR", 400);

        // același răspuns ca pagina de căutare, pentru aceleași filtre
        Set<String> expected = alertSource.findAlertable().stream()
                .filter(search -> searchService.search(search.criteria(), PageRequest.of(0, 50)).items().stream()
                        .anyMatch(item -> item.id().equals(listing)))
                .map(AlertableSearch::name)
                .collect(Collectors.toSet());

        assertEquals(Set.of("Cluj EUR", "Oriunde"), expected);
        assertEquals(expected, matchingNames(listing));
    }

    @Test
    void cityMatchIgnoresCaseAndDiacritics() throws Exception {
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        createSearch(tenant, "Iasi", "{ \"city\": \"IASI\" }", "INSTANT");

        long listing = createListing(landlord, "Iași", "EUR", 300);

        assertEquals(Set.of("Iasi"), matchingNames(listing));
    }

    @Test
    void inactiveListingTriggersNoAlert() throws Exception {
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        createSearch(tenant, "Oriunde", "{}", "INSTANT");
        long listing = createListing(landlord, "Cluj-Napoca", "EUR", 400);
        assertEquals(Set.of("Oriunde"), matchingNames(listing));

        Listing stored = listingRepository.findById(listing).orElseThrow();
        stored.setStatus(ListingStatus.RENTED);
        listingRepository.save(stored);

        assertTrue(matchingNames(listing).isEmpty());
        assertTrue(matcher.findMatching(new ListingActivatedEvent(999_999L, ListingActivatedEvent.Reason.NEW))
                .isEmpty());
    }

    @Test
    void currencyIsPartOfTheMatch() throws Exception {
        String landlord = registerAndLogin("owner@test.ro", "LANDLORD");
        String tenant = registerAndLogin("tenant@test.ro", "TENANT");
        createSearch(tenant, "Plafon 500 EUR", "{ \"maxPrice\": 500, \"currency\": \"EUR\" }", "INSTANT");

        long inRon = createListing(landlord, "Cluj-Napoca", "RON", 400);
        long inEur = createListing(landlord, "Cluj-Napoca", "EUR", 400);

        assertTrue(matchingNames(inRon).isEmpty(), "400 RON nu intră într-un plafon de 500 EUR");
        assertEquals(Set.of("Plafon 500 EUR"), matchingNames(inEur));
        assertEquals(List.of(Currency.EUR),
                searchService.findActiveByIds(List.of(inEur)).stream().map(l -> l.currency()).toList());
    }
}
