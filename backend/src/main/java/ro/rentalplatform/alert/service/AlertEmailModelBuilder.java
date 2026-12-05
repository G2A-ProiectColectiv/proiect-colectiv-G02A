package ro.rentalplatform.alert.service;

import org.springframework.stereotype.Component;
import ro.rentalplatform.alert.unsubscribe.UnsubscribeTokenService;
import ro.rentalplatform.listing.dto.ListingSummaryDto;
import ro.rentalplatform.notification.FrontendLinkBuilder;
import ro.rentalplatform.savedsearch.domain.AlertFrequency;
import ro.rentalplatform.savedsearch.service.AlertableSearch;

import java.util.List;
import java.util.Map;

/**
 * Datele emailului de alertă: numele căutării, anunțurile și linkurile „Gestionează” și „Dezabonează-mă”
 * (ALERT-08, ALERT-09). Conține doar date publice ale anunțurilor, nu date personale ale altor utilizatori.
 */
@Component
public class AlertEmailModelBuilder {

    private final FrontendLinkBuilder links;
    private final UnsubscribeTokenService tokenService;

    public AlertEmailModelBuilder(FrontendLinkBuilder links, UnsubscribeTokenService tokenService) {
        this.links = links;
        this.tokenService = tokenService;
    }

    public String subject(AlertableSearch search) {
        return "Anunțuri noi pentru căutarea „" + search.name() + "”";
    }

    /**
     * @param shown      anunțurile afișate în email (cel mult câte permite configurarea)
     * @param extraCount câte anunțuri potrivite au rămas în afara listei („și încă N”)
     */
    public Map<String, Object> build(AlertableSearch search, List<ListingSummaryDto> shown, int extraCount) {
        List<Map<String, Object>> listings = shown.stream().map(this::listingModel).toList();
        String token = tokenService.create(search.id(), search.userId());
        return Map.of(
                "searchName", search.name(),
                "frequencyLabel", frequencyLabel(search.frequency()),
                "listings", listings,
                "extraCount", extraCount,
                "manageUrl", links.link("/saved-searches"),
                "unsubscribeUrl", links.link("/unsubscribe", "token", token));
    }

    private Map<String, Object> listingModel(ListingSummaryDto listing) {
        return Map.of(
                "title", listing.title(),
                "price", listing.price().stripTrailingZeros().toPlainString() + " " + listing.currency(),
                "city", listing.city(),
                "rooms", listing.rooms(),
                "areaSqm", listing.areaSqm().stripTrailingZeros().toPlainString(),
                "url", links.link("/listings/" + listing.id()));
    }

    private String frequencyLabel(AlertFrequency frequency) {
        return switch (frequency) {
            case INSTANT -> "imediat";
            case DAILY -> "zilnic";
            case WEEKLY -> "săptămânal";
            case OFF -> "oprită";
        };
    }
}
