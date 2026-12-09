package ro.rentalplatform.geo.provider.ors;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import ro.rentalplatform.geo.config.GeoProperties;
import ro.rentalplatform.geo.infra.ApiQuotaService;
import ro.rentalplatform.geo.infra.GeoProvider;
import ro.rentalplatform.geo.infra.ProviderUnavailableException;
import ro.rentalplatform.geo.infra.ResilientCaller;
import ro.rentalplatform.geo.provider.RoutingProvider;
import ro.rentalplatform.geo.provider.model.GeoPoint;
import ro.rentalplatform.geo.provider.model.MatrixEntry;
import ro.rentalplatform.geo.provider.model.RouteResult;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Implementarea {@link RoutingProvider} peste OpenRouteService (GEOD-01, GEOD-02, GEOD-06). */
@Service
public class OpenRouteServiceRoutingProvider implements RoutingProvider {

    public static final String WALKING_PROFILE = "foot-walking";
    public static final int MAX_MATRIX_DESTINATIONS = 49;

    private static final Pattern PROFILE_PATTERN = Pattern.compile("[a-z-]+");

    private final RestClient orsRestClient;
    private final GeoProperties geoProperties;
    private final ResilientCaller resilientCaller;
    private final ApiQuotaService apiQuotaService;
    private final OrsResponseParser responseParser;

    public OpenRouteServiceRoutingProvider(
            @Qualifier("orsRestClient") RestClient orsRestClient,
            GeoProperties geoProperties,
            ResilientCaller resilientCaller,
            ApiQuotaService apiQuotaService,
            OrsResponseParser responseParser
    ) {
        this.orsRestClient = orsRestClient;
        this.geoProperties = geoProperties;
        this.resilientCaller = resilientCaller;
        this.apiQuotaService = apiQuotaService;
        this.responseParser = responseParser;
    }

    @Override
    public List<MatrixEntry> walkingMatrix(GeoPoint origin, List<GeoPoint> destinations) {
        if (origin == null) {
            throw new IllegalArgumentException("Originea este obligatorie.");
        }
        if (destinations == null || destinations.isEmpty()) {
            return List.of();
        }
        if (destinations.size() > MAX_MATRIX_DESTINATIONS) {
            throw new IllegalArgumentException(
                    "Numărul maxim de destinații pentru o matrice este " + MAX_MATRIX_DESTINATIONS + "."
            );
        }

        String apiKey = requireApiKey(GeoProvider.ORS_MATRIX);
        apiQuotaService.acquireOrThrow(GeoProvider.ORS_MATRIX);

        List<double[]> locations = new ArrayList<>(1 + destinations.size());
        locations.add(toOrsCoords(origin));
        List<Integer> destinationIndices = new ArrayList<>(destinations.size());
        for (int i = 0; i < destinations.size(); i++) {
            locations.add(toOrsCoords(destinations.get(i)));
            destinationIndices.add(i + 1);
        }

        MatrixRequest requestBody = new MatrixRequest(
                locations,
                List.of(0),
                destinationIndices,
                List.of("distance", "duration"),
                "m"
        );

        GeoProperties.OrsProperties orsProps = geoProperties.getOrs();
        String responseBody = resilientCaller.execute(
                GeoProvider.ORS_MATRIX.key(),
                orsProps.getMaxRetries(),
                orsProps.getRetryBackoff(),
                () -> orsRestClient.post()
                        .uri("/v2/matrix/{profile}", WALKING_PROFILE)
                        .header(HttpHeaders.AUTHORIZATION, apiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .body(requestBody)
                        .retrieve()
                        .body(String.class)
        );

        return responseParser.parseMatrix(responseBody, destinations.size());
    }

    @Override
    public RouteResult route(GeoPoint origin, GeoPoint destination, String profile) {
        if (origin == null || destination == null) {
            throw new IllegalArgumentException("Originea și destinația sunt obligatorii.");
        }
        if (profile == null || !PROFILE_PATTERN.matcher(profile).matches()) {
            throw new IllegalArgumentException("Profil de rutare invalid.");
        }

        String apiKey = requireApiKey(GeoProvider.ORS_DIRECTIONS);
        apiQuotaService.acquireOrThrow(GeoProvider.ORS_DIRECTIONS);

        DirectionsRequest requestBody = new DirectionsRequest(
                List.of(toOrsCoords(origin), toOrsCoords(destination)),
                false
        );

        GeoProperties.OrsProperties orsProps = geoProperties.getOrs();
        String responseBody = resilientCaller.execute(
                GeoProvider.ORS_DIRECTIONS.key(),
                orsProps.getMaxRetries(),
                orsProps.getRetryBackoff(),
                () -> orsRestClient.post()
                        .uri("/v2/directions/{profile}", profile)
                        .header(HttpHeaders.AUTHORIZATION, apiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .body(requestBody)
                        .retrieve()
                        .body(String.class)
        );

        return responseParser.parseRoute(responseBody);
    }

    private String requireApiKey(GeoProvider provider) {
        String apiKey = geoProperties.getOrs().getApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            throw new ProviderUnavailableException(
                    provider.key(),
                    "Cheia ORS_API_KEY nu este configurată."
            );
        }
        return apiKey.trim();
    }

    private double[] toOrsCoords(GeoPoint point) {
        return new double[] {point.longitude(), point.latitude()};
    }

    private record MatrixRequest(
            List<double[]> locations,
            List<Integer> sources,
            List<Integer> destinations,
            List<String> metrics,
            String units
    ) {
    }

    private record DirectionsRequest(
            List<double[]> coordinates,
            boolean instructions
    ) {
    }
}
