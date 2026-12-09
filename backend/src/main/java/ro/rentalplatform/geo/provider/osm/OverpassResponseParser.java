package ro.rentalplatform.geo.provider.osm;

import org.springframework.stereotype.Component;
import ro.rentalplatform.geo.config.PlaceCategoryRegistry;
import ro.rentalplatform.geo.infra.GeoProvider;
import ro.rentalplatform.geo.infra.ProviderUnavailableException;
import ro.rentalplatform.geo.provider.model.PlaceCandidate;
import ro.rentalplatform.geo.provider.model.PlaceCategory;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Parsează răspunsul JSON de la Overpass API în candidați de facilități. */
@Component
public class OverpassResponseParser {

    private static final int MAX_NAME_LENGTH = 200;

    private final PlaceCategoryRegistry categoryRegistry;
    private final JsonMapper mapper = JsonMapper.builder().build();

    public OverpassResponseParser(PlaceCategoryRegistry categoryRegistry) {
        this.categoryRegistry = categoryRegistry;
    }

    public List<PlaceCandidate> parse(String responseBody, Set<PlaceCategory> requestedCategories) {
        if (responseBody == null || responseBody.isBlank()) {
            return List.of();
        }
        if (requestedCategories == null || requestedCategories.isEmpty()) {
            return List.of();
        }

        JsonNode root;
        try {
            root = mapper.readTree(responseBody);
        } catch (JacksonException ex) {
            throw new ProviderUnavailableException(
                    GeoProvider.OVERPASS.key(),
                    "Răspuns JSON invalid de la Overpass.",
                    ex
            );
        }

        JsonNode elements = root.path("elements");
        if (!elements.isArray()) {
            return List.of();
        }

        List<PlaceCandidate> results = new ArrayList<>();
        Set<String> seenKeys = new HashSet<>();

        for (JsonNode element : elements) {
            parseElement(element, requestedCategories).ifPresent(candidate -> {
                String dedupKey = candidate.category().name() + ":" + candidate.osmId();
                if (seenKeys.add(dedupKey)) {
                    results.add(candidate);
                }
            });
        }

        return List.copyOf(results);
    }

    private Optional<PlaceCandidate> parseElement(JsonNode element, Set<PlaceCategory> requestedCategories) {
        String osmType = element.path("type").asString("").trim();
        JsonNode idNode = element.path("id");
        if (osmType.isEmpty() || !idNode.isIntegralNumber()) {
            return Optional.empty();
        }
        String osmId = osmType + "/" + idNode.asLong();

        Coordinates coords = extractCoordinates(element);
        if (coords == null) {
            return Optional.empty();
        }

        Map<String, String> tags = extractTags(element.path("tags"));
        if (tags.isEmpty()) {
            return Optional.empty();
        }

        PlaceCategoryRegistry.CategoryMatch match = matchRequestedCategory(tags, requestedCategories);
        if (match == null) {
            return Optional.empty();
        }

        String name = resolveDisplayName(tags, match.subtypeLabel());
        return Optional.of(new PlaceCandidate(
                osmId,
                match.category(),
                match.subtypeLabel(),
                name,
                coords.latitude(),
                coords.longitude()
        ));
    }

    private Coordinates extractCoordinates(JsonNode element) {
        JsonNode latNode = element.path("lat");
        JsonNode lonNode = element.path("lon");
        if (!latNode.isNumber() || !lonNode.isNumber()) {
            JsonNode center = element.path("center");
            latNode = center.path("lat");
            lonNode = center.path("lon");
        }
        if (!latNode.isNumber() || !lonNode.isNumber()) {
            return null;
        }
        double lat = latNode.asDouble();
        double lon = lonNode.asDouble();
        if (!Double.isFinite(lat) || !Double.isFinite(lon)
                || lat < -90.0 || lat > 90.0
                || lon < -180.0 || lon > 180.0) {
            return null;
        }
        return new Coordinates(lat, lon);
    }

    private Map<String, String> extractTags(JsonNode tagsNode) {
        if (!tagsNode.isObject()) {
            return Map.of();
        }
        Map<String, String> tags = new LinkedHashMap<>();
        for (Map.Entry<String, JsonNode> entry : tagsNode.properties()) {
            JsonNode value = entry.getValue();
            if (value != null && value.isString()) {
                tags.put(entry.getKey(), value.stringValue());
            }
        }
        return tags;
    }

    private PlaceCategoryRegistry.CategoryMatch matchRequestedCategory(
            Map<String, String> tags,
            Set<PlaceCategory> requestedCategories
    ) {
        for (PlaceCategoryRegistry.CategoryDefinition definition : categoryRegistry.getAllDefinitions()) {
            if (!requestedCategories.contains(definition.category())) {
                continue;
            }
            Optional<String> subtypeLabel = categoryRegistry.resolveSubtypeLabel(definition.category(), tags);
            if (subtypeLabel.isPresent()) {
                return new PlaceCategoryRegistry.CategoryMatch(definition.category(), subtypeLabel.get());
            }
        }
        return null;
    }

    private String resolveDisplayName(Map<String, String> tags, String fallbackSubtype) {
        String candidate = firstNonBlank(tags.get("name"), tags.get("brand"), tags.get("operator"), fallbackSubtype);
        String trimmed = candidate.trim();
        if (trimmed.length() > MAX_NAME_LENGTH) {
            return trimmed.substring(0, MAX_NAME_LENGTH);
        }
        return trimmed;
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return "";
    }

    private record Coordinates(double latitude, double longitude) {
    }
}
