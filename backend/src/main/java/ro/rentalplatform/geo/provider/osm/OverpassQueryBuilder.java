package ro.rentalplatform.geo.provider.osm;

import org.springframework.stereotype.Component;
import ro.rentalplatform.geo.config.GeoProperties;
import ro.rentalplatform.geo.config.PlaceCategoryRegistry;
import ro.rentalplatform.geo.provider.model.GeoPoint;
import ro.rentalplatform.geo.provider.model.PlaceCategory;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Construiește interogări Overpass QL compacte din configurația categoriilor (GEOD-02, GEOD-09). */
@Component
public class OverpassQueryBuilder {

    private static final int CELL_MARGIN_BUFFER_METERS = 800;

    private final PlaceCategoryRegistry categoryRegistry;
    private final GeoProperties geoProperties;

    public OverpassQueryBuilder(PlaceCategoryRegistry categoryRegistry, GeoProperties geoProperties) {
        this.categoryRegistry = categoryRegistry;
        this.geoProperties = geoProperties;
    }

    public String buildQuery(GeoPoint center, int radiusMeters, Set<PlaceCategory> categories) {
        if (center == null) {
            throw new IllegalArgumentException("Punctul central este obligatoriu.");
        }
        if (radiusMeters <= 0) {
            throw new IllegalArgumentException("Raza de căutare trebuie să fie pozitivă.");
        }
        if (categories == null || categories.isEmpty()) {
            throw new IllegalArgumentException("Este necesară cel puțin o categorie.");
        }

        int readSeconds = (int) geoProperties.getOverpass().getReadTimeout().toSeconds();
        int timeoutSeconds = Math.max(10, Math.min(25, readSeconds - 5));
        String lat = String.format(Locale.ROOT, "%.6f", center.latitude());
        String lon = String.format(Locale.ROOT, "%.6f", center.longitude());

        Map<RadiusKey, Set<String>> groupedTags = new LinkedHashMap<>();
        for (PlaceCategoryRegistry.CategoryDefinition definition : categoryRegistry.getAllDefinitions()) {
            if (!categories.contains(definition.category())) {
                continue;
            }
            int effectiveRadius = Math.min(radiusMeters, definition.radiusM() + CELL_MARGIN_BUFFER_METERS);
            for (PlaceCategoryRegistry.OsmTagRule rule : definition.tags()) {
                groupedTags.computeIfAbsent(new RadiusKey(effectiveRadius, rule.key()), k -> new LinkedHashSet<>())
                        .add(rule.value());
            }
        }

        if (groupedTags.isEmpty()) {
            throw new IllegalArgumentException("Nu există reguli OSM pentru categoriile cerute.");
        }

        StringBuilder query = new StringBuilder();
        query.append("[out:json][timeout:").append(timeoutSeconds).append("];\n(\n");
        for (Map.Entry<RadiusKey, Set<String>> entry : groupedTags.entrySet()) {
            RadiusKey radiusKey = entry.getKey();
            Set<String> values = entry.getValue();
            String escapedKey = escapeValue(radiusKey.key());

            if (values.size() == 1) {
                String single = escapeValue(values.iterator().next());
                query.append("  nw[\"")
                        .append(escapedKey)
                        .append("\"=\"")
                        .append(single);
            } else {
                String pattern = values.stream()
                        .map(this::escapeRegexValue)
                        .collect(Collectors.joining("|", "^(", ")$"));
                query.append("  nw[\"")
                        .append(escapedKey)
                        .append("\"~\"")
                        .append(escapeValue(pattern));
            }

            query.append("\"](around:")
                    .append(radiusKey.radiusMeters())
                    .append(',')
                    .append(lat)
                    .append(',')
                    .append(lon)
                    .append(");\n");
        }
        query.append(");\nout center tags;");
        return query.toString();
    }

    private String escapeValue(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private String escapeRegexValue(String value) {
        return value.replaceAll("([\\\\.^$|?*+()\\[\\]{}])", "\\\\$1");
    }

    private record RadiusKey(int radiusMeters, String key) {
    }
}
