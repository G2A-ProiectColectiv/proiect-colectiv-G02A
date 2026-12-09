package ro.rentalplatform.geo.provider.ors;

import org.springframework.stereotype.Component;
import ro.rentalplatform.geo.infra.GeoProvider;
import ro.rentalplatform.geo.infra.ProviderUnavailableException;
import ro.rentalplatform.geo.provider.model.MatrixEntry;
import ro.rentalplatform.geo.provider.model.RouteResult;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.List;

/** Parsează răspunsurile JSON de la OpenRouteService (matrice de distanțe și direcții). */
@Component
public class OrsResponseParser {

    private final JsonMapper mapper = JsonMapper.builder().build();

    public List<MatrixEntry> parseMatrix(String responseBody, int expectedDestinations) {
        if (expectedDestinations <= 0) {
            return List.of();
        }
        JsonNode root = parseTree(responseBody, GeoProvider.ORS_MATRIX);

        JsonNode distancesRow = root.path("distances").path(0);
        JsonNode durationsRow = root.path("durations").path(0);
        if (!distancesRow.isArray() || !durationsRow.isArray()
                || distancesRow.size() < expectedDestinations
                || durationsRow.size() < expectedDestinations) {
            throw new ProviderUnavailableException(
                    GeoProvider.ORS_MATRIX.key(),
                    "Răspuns incomplet de la OpenRouteService Matrix."
            );
        }

        List<MatrixEntry> entries = new ArrayList<>(expectedDestinations);
        for (int i = 0; i < expectedDestinations; i++) {
            JsonNode distNode = distancesRow.get(i);
            JsonNode durNode = durationsRow.get(i);
            if (distNode != null && distNode.isNumber() && durNode != null && durNode.isNumber()) {
                entries.add(new MatrixEntry(
                        i,
                        (int) Math.round(distNode.asDouble()),
                        (int) Math.round(durNode.asDouble())
                ));
            } else {
                entries.add(new MatrixEntry(i, null, null));
            }
        }
        return List.copyOf(entries);
    }

    public RouteResult parseRoute(String responseBody) {
        JsonNode root = parseTree(responseBody, GeoProvider.ORS_DIRECTIONS);

        JsonNode routes = root.path("routes");
        if (!routes.isArray() || routes.isEmpty()) {
            throw new ProviderUnavailableException(
                    GeoProvider.ORS_DIRECTIONS.key(),
                    "OpenRouteService nu a întors niciun traseu."
            );
        }

        JsonNode first = routes.get(0);
        JsonNode summary = first.path("summary");
        JsonNode distanceNode = summary.path("distance");
        JsonNode durationNode = summary.path("duration");
        String geometry = first.path("geometry").asString("");

        if (!distanceNode.isNumber() || !durationNode.isNumber() || geometry.isBlank()) {
            throw new ProviderUnavailableException(
                    GeoProvider.ORS_DIRECTIONS.key(),
                    "Răspuns invalid pentru traseu de la OpenRouteService."
            );
        }

        return new RouteResult(
                (int) Math.round(distanceNode.asDouble()),
                (int) Math.round(durationNode.asDouble()),
                geometry
        );
    }

    private JsonNode parseTree(String responseBody, GeoProvider provider) {
        if (responseBody == null || responseBody.isBlank()) {
            throw new ProviderUnavailableException(
                    provider.key(),
                    "Răspuns gol de la OpenRouteService."
            );
        }
        try {
            return mapper.readTree(responseBody);
        } catch (JacksonException ex) {
            throw new ProviderUnavailableException(
                    provider.key(),
                    "Răspuns JSON invalid de la OpenRouteService.",
                    ex
            );
        }
    }
}
