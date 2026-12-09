package ro.rentalplatform.geo.provider.osm;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import ro.rentalplatform.geo.config.GeoProperties;
import ro.rentalplatform.geo.infra.ApiQuotaService;
import ro.rentalplatform.geo.infra.GeoProvider;
import ro.rentalplatform.geo.infra.ProviderUnavailableException;
import ro.rentalplatform.geo.infra.ResilientCaller;
import ro.rentalplatform.geo.provider.PlacesProvider;
import ro.rentalplatform.geo.provider.model.GeoPoint;
import ro.rentalplatform.geo.provider.model.PlaceCandidate;
import ro.rentalplatform.geo.provider.model.PlaceCategory;

import java.util.List;
import java.util.Set;

/** Implementarea {@link PlacesProvider} peste Overpass API (OpenStreetMap) (GEOD-01, GEOD-02). */
@Service
public class OverpassPlacesProvider implements PlacesProvider {

    private final RestClient overpassRestClient;
    private final GeoProperties geoProperties;
    private final ResilientCaller resilientCaller;
    private final ApiQuotaService apiQuotaService;
    private final OverpassQueryBuilder queryBuilder;
    private final OverpassResponseParser responseParser;

    public OverpassPlacesProvider(
            @Qualifier("overpassRestClient") RestClient overpassRestClient,
            GeoProperties geoProperties,
            ResilientCaller resilientCaller,
            ApiQuotaService apiQuotaService,
            OverpassQueryBuilder queryBuilder,
            OverpassResponseParser responseParser
    ) {
        this.overpassRestClient = overpassRestClient;
        this.geoProperties = geoProperties;
        this.resilientCaller = resilientCaller;
        this.apiQuotaService = apiQuotaService;
        this.queryBuilder = queryBuilder;
        this.responseParser = responseParser;
    }

    @Override
    public List<PlaceCandidate> findPlaces(GeoPoint center, int radiusMeters, Set<PlaceCategory> categories) {
        if (categories == null || categories.isEmpty()) {
            return List.of();
        }
        if (center == null) {
            throw new IllegalArgumentException("Punctul central este obligatoriu.");
        }
        if (radiusMeters <= 0) {
            throw new IllegalArgumentException("Raza de căutare trebuie să fie pozitivă.");
        }

        apiQuotaService.acquireOrThrow(GeoProvider.OVERPASS);

        String query = queryBuilder.buildQuery(center, radiusMeters, categories);
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("data", query);

        GeoProperties.OverpassProperties overpassProps = geoProperties.getOverpass();
        String responseBody = resilientCaller.execute(
                GeoProvider.OVERPASS.key(),
                overpassProps.getMaxRetries(),
                overpassProps.getRetryBackoff(),
                () -> {
                    String body = overpassRestClient.post()
                            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                            .accept(MediaType.APPLICATION_JSON)
                            .body(form)
                            .retrieve()
                            .body(String.class);
                    if (body == null || body.isBlank()) {
                        throw new ProviderUnavailableException(
                                GeoProvider.OVERPASS.key(),
                                "Răspuns gol de la Overpass."
                        );
                    }
                    return body;
                }
        );

        return responseParser.parse(responseBody, categories);
    }
}
